/* ============================================================
   校园书市 公共脚本
   包含：请求封装、顶部导航、卡片渲染、分页、图片上传、提示
   ============================================================ */
const API_BASE = 'api/';

let CURRENT_USER = null;
let SUBJECT_CACHE = null;

/* ---------------- 基础工具 ---------------- */

function esc(value) {
    return String(value === undefined || value === null ? '' : value).replace(/[&<>"']/g, function (c) {
        return {'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c];
    });
}

function money(value) {
    return Number(value || 0).toFixed(2);
}

/** 把 2025-12-23T10:30:00 显示成 2025-12-23 10:30 */
function dt(value) {
    if (!value) return '-';
    return String(value).replace('T', ' ').substring(0, 16);
}

function param(name) {
    return new URLSearchParams(location.search).get(name);
}

function buildQuery(params) {
    if (!params) return '';
    const parts = [];
    Object.keys(params).forEach(function (key) {
        const value = params[key];
        if (value !== undefined && value !== null && value !== '') {
            parts.push(encodeURIComponent(key) + '=' + encodeURIComponent(value));
        }
    });
    return parts.length ? '?' + parts.join('&') : '';
}

function toast(message, type) {
    const box = document.createElement('div');
    box.className = 'toast ' + (type || 'info');
    box.textContent = message;
    document.body.appendChild(box);
    setTimeout(function () {
        box.remove();
    }, 2400);
}

/* ---------------- 请求封装 ---------------- */

async function request(path, options) {
    const opt = options || {};
    const config = {
        method: opt.method || 'GET',
        headers: {'Accept': 'application/json'}
    };
    if (opt.body !== undefined) {
        config.headers['Content-Type'] = 'application/json';
        config.body = JSON.stringify(opt.body);
    }

    let response;
    try {
        response = await fetch(API_BASE + path + buildQuery(opt.params), config);
    } catch (e) {
        if (!opt.silent) toast('网络异常，请确认服务已经启动', 'error');
        throw e;
    }

    let payload = null;
    try {
        payload = await response.json();
    } catch (e) {
        payload = null;
    }

    if (response.status === 401) {
        if (!opt.silent) {
            toast('请先登录', 'error');
            setTimeout(function () {
                location.href = 'signin.html?back=' + encodeURIComponent(location.pathname + location.search);
            }, 700);
        }
        throw new Error('未登录');
    }
    if (!response.ok || !payload || payload.code !== 200) {
        const message = (payload && payload.message) || ('请求失败（' + response.status + '）');
        if (!opt.silent) toast(message, 'error');
        throw new Error(message);
    }
    return payload.data;
}

const api = {
    get: function (path, params, options) {
        return request(path, Object.assign({}, options || {}, {params: params}));
    },
    post: function (path, body, options) {
        return request(path, Object.assign({}, options || {}, {method: 'POST', body: body}));
    },
    put: function (path, body, options) {
        return request(path, Object.assign({}, options || {}, {method: 'PUT', body: body}));
    },
    del: function (path, options) {
        return request(path, Object.assign({}, options || {}, {method: 'DELETE'}));
    }
};

/* ---------------- 登录状态与导航 ---------------- */

async function loadUser() {
    try {
        CURRENT_USER = await api.get('session/current', null, {silent: true});
    } catch (e) {
        CURRENT_USER = null;
    }
    return CURRENT_USER;
}

function requireLogin() {
    if (!CURRENT_USER) {
        location.href = 'signin.html?back=' + encodeURIComponent(location.pathname + location.search);
        return false;
    }
    return true;
}

/** 渲染顶部导航，active 传入当前页面的标识 */
async function renderHeader(active) {
    const holder = document.getElementById('siteHeader');
    await loadUser();
    if (!holder) return CURRENT_USER;

    const navItems = [
        {key: 'home', text: '教材市场', href: 'home.html'},
        {key: 'wishes', text: '教材求购', href: 'wishes.html'}
    ];
    if (CURRENT_USER) {
        navItems.push({key: 'sell', text: '发布教材', href: 'sell.html'});
        navItems.push({key: 'my-listings', text: '我的发布', href: 'my-listings.html'});
        navItems.push({key: 'my-trades', text: '我的订单', href: 'my-trades.html'});
        navItems.push({key: 'bookmarks', text: '我的收藏', href: 'bookmarks.html'});
    }
    if (CURRENT_USER && CURRENT_USER.role >= 1) {
        navItems.push({key: 'manage', text: '后台管理', href: 'manage.html'});
    }

    const navHtml = navItems.map(function (item) {
        return '<a href="' + item.href + '"' + (item.key === active ? ' class="active"' : '') + '>'
            + item.text + '</a>';
    }).join('');

    let rightHtml;
    if (CURRENT_USER) {
        rightHtml = '<a class="head-user" href="account.html">' + esc(CURRENT_USER.displayName)
            + '<small>信用分 ' + esc(CURRENT_USER.creditPoints) + '</small></a>'
            + '<button class="btn btn-ghost btn-sm" id="logoutBtn">退出</button>';
    } else {
        rightHtml = '<a class="btn btn-ghost btn-sm" href="signin.html">登录</a>'
            + '<a class="btn btn-sm" href="signup.html">注册</a>';
    }

    holder.className = 'site-head';
    holder.innerHTML = '<div class="head-inner">'
        + '<a class="logo" href="home.html">校园书市<span>CAMPUS BOOKS</span></a>'
        + '<nav class="main-nav">' + navHtml + '</nav>'
        + '<div class="head-right">' + rightHtml + '</div>'
        + '</div>';

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.onclick = async function () {
            try {
                await api.post('session/logout');
            } catch (e) {
                // 退出失败也跳转首页
            }
            location.href = 'home.html';
        };
    }
    return CURRENT_USER;
}

/* ---------------- 教材卡片 ---------------- */

function coverHtml(path, alt) {
    if (path) {
        return '<img src="' + esc(path) + '" alt="' + esc(alt) + '" loading="lazy">';
    }
    return '<span>暂无封面</span>';
}

function bookCard(book) {
    return '<a class="book-card" href="detail.html?id=' + book.id + '">'
        + '<div class="cover">' + coverHtml(book.coverPath, book.bookName) + '</div>'
        + '<div class="book-body">'
        + '<div class="book-title">' + esc(book.bookName) + '</div>'
        + '<div class="book-meta">' + esc(book.wearLabel || '') + ' · ' + esc(book.subjectName || '未分类') + '</div>'
        + '<div class="book-foot"><span class="price">' + money(book.salePrice) + '</span>'
        + '<span class="muted">' + esc(book.ownerName || '同学') + '</span></div>'
        + '</div></a>';
}

function emptyHtml(text) {
    return '<div class="empty">' + esc(text) + '</div>';
}

function pagerHtml(pageData) {
    const page = pageData.page || 1;
    const pages = pageData.pages || 0;
    if (pages <= 1) return '';
    const buttons = [];
    buttons.push('<button class="page-btn" data-page="' + (page - 1) + '"'
        + (page <= 1 ? ' disabled' : '') + '>上一页</button>');
    let gapShown = false;
    for (let i = 1; i <= pages; i++) {
        if (i === 1 || i === pages || Math.abs(i - page) <= 2) {
            buttons.push('<button class="page-btn' + (i === page ? ' active' : '') + '" data-page="' + i + '">'
                + i + '</button>');
            gapShown = false;
        } else if (!gapShown) {
            buttons.push('<span class="page-gap">...</span>');
            gapShown = true;
        }
    }
    buttons.push('<button class="page-btn" data-page="' + (page + 1) + '"'
        + (page >= pages ? ' disabled' : '') + '>下一页</button>');
    return buttons.join('');
}

function bindPager(holder, pageData, onGo) {
    if (!holder) return;
    holder.innerHTML = pagerHtml(pageData);
    const buttons = holder.querySelectorAll('button[data-page]');
    buttons.forEach(function (btn) {
        btn.onclick = function () {
            const target = Number(btn.dataset.page);
            if (target >= 1 && target <= (pageData.pages || 0)) {
                onGo(target);
            }
        };
    });
}

/* ---------------- 学科下拉与筛选 ---------------- */

async function loadSubjects() {
    if (SUBJECT_CACHE) return SUBJECT_CACHE;
    SUBJECT_CACHE = await api.get('subjects');
    return SUBJECT_CACHE;
}

function subjectOptionsHtml(subjects, selectedId) {
    let html = '<option value="">全部学科</option>';
    subjects.forEach(function (subject) {
        html += '<option value="' + subject.id + '"'
            + (String(subject.id) === String(selectedId) ? ' selected' : '') + '>'
            + esc(subject.subjectName) + '</option>';
    });
    return html;
}

function wearOptionsHtml(selected) {
    const levels = [
        {value: 1, text: '几乎全新'},
        {value: 2, text: '轻微笔记'},
        {value: 3, text: '正常使用'},
        {value: 4, text: '笔记较多'},
        {value: 5, text: '明显磨损'}
    ];
    let html = '';
    levels.forEach(function (level) {
        html += '<option value="' + level.value + '"'
            + (Number(selected) === level.value ? ' selected' : '') + '>' + level.text + '</option>';
    });
    return html;
}

function starsHtml(star) {
    const n = Math.max(0, Math.min(5, Math.round(Number(star) || 0)));
    return '<span class="star">' + '★'.repeat(n) + '☆'.repeat(5 - n) + '</span>';
}

/* ---------------- 图片上传（压缩后转 Base64） ---------------- */

async function uploadImage(file) {
    if (!file) return null;
    if (!/^image\//.test(file.type)) {
        throw new Error('请选择图片文件');
    }
    if (file.size > 8 * 1024 * 1024) {
        throw new Error('图片不能超过 8MB');
    }

    const dataUrl = await new Promise(function (resolve, reject) {
        const reader = new FileReader();
        reader.onload = function () {
            resolve(reader.result);
        };
        reader.onerror = function () {
            reject(new Error('读取图片失败'));
        };
        reader.readAsDataURL(file);
    });

    const image = await new Promise(function (resolve, reject) {
        const img = new Image();
        img.onload = function () {
            resolve(img);
        };
        img.onerror = function () {
            reject(new Error('图片解析失败'));
        };
        img.src = dataUrl;
    });

    const scale = Math.min(1, 900 / Math.max(image.width, image.height));
    let output = dataUrl;
    if (scale < 1 || dataUrl.length > 400000) {
        const canvas = document.createElement('canvas');
        canvas.width = Math.round(image.width * scale);
        canvas.height = Math.round(image.height * scale);
        canvas.getContext('2d').drawImage(image, 0, 0, canvas.width, canvas.height);
        output = canvas.toDataURL('image/jpeg', 0.82);
    }
    return api.post('uploads/image', {fileName: file.name, contentBase64: output});
}
