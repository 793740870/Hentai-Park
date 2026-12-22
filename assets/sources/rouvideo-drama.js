/* rou.video AI 短剧源：剧集列表拆分到 AI 短剧域，分集映射到独立视频 ID。 */
Park.register({
  i18n: {
    "zh-Hant": {
      "肉视频": "肉視頻",
      "肉视频短剧": "肉視頻短劇",
      "成人视频库，支持分类、搜索与原生 HLS 播放": "成人影片庫，支援分類、搜尋與原生 HLS 播放",
      "AI短剧，支持推荐、搜索和分集播放": "AI短劇，支援推薦、搜尋和分集播放",
      "国产AV": "國產AV",
      "麻豆传媒": "麻豆傳媒",
      "自拍流出": "自拍流出",
      "探花": "探花",
      "现代": "現代",
      "都市": "都市",
      "熟女": "熟女"
    },
    "ja": {
      "肉视频": "RouVideo",
      "肉视频短剧": "RouVideo ショートドラマ",
      "成人视频库，支持分类、搜索与原生 HLS 播放": "カテゴリ、検索、ネイティブ HLS 再生に対応する成人動画",
      "AI短剧，支持推荐、搜索和分集播放": "おすすめ、検索、エピソード再生に対応する AI ショートドラマ",
      "国产AV": "中国AV",
      "麻豆传媒": "麻豆メディア",
      "自拍流出": "自撮り",
      "探花": "出会い動画",
      "现代": "現代",
      "都市": "都市",
      "熟女": "熟女"
    },
    "ko": {
      "肉视频": "RouVideo",
      "肉视频短剧": "RouVideo 숏드라마",
      "成人视频库，支持分类、搜索与原生 HLS 播放": "분류, 검색 및 기본 HLS 재생을 지원하는 성인 동영상",
      "AI短剧，支持推荐、搜索和分集播放": "추천, 검색 및 회차별 재생을 지원하는 AI 숏드라마",
      "国产AV": "중국 AV",
      "麻豆传媒": "마도우 미디어",
      "自拍流出": "셀프 촬영",
      "探花": "만남 영상",
      "现代": "현대",
      "都市": "도시",
      "熟女": "성숙한 여성"
    },
    "en": {
      "肉视频": "RouVideo",
      "肉视频短剧": "RouVideo Shorts",
      "成人视频库，支持分类、搜索与原生 HLS 播放": "Adult video library with categories, search and native HLS playback",
      "AI短剧，支持推荐、搜索和分集播放": "AI short dramas with recommendations, search and episode playback",
      "国产AV": "Chinese AV",
      "麻豆传媒": "Madou Media",
      "自拍流出": "Amateur",
      "探花": "Dating videos",
      "现代": "Modern",
      "都市": "Urban",
      "熟女": "Mature"
    },
    "es": {
      "肉视频": "RouVideo",
      "肉视频短剧": "Series cortas RouVideo",
      "成人视频库，支持分类、搜索与原生 HLS 播放": "Vídeos para adultos con categorías, búsqueda y reproducción HLS nativa",
      "AI短剧，支持推荐、搜索和分集播放": "Series cortas de IA con recomendaciones, búsqueda y episodios",
      "国产AV": "AV chino",
      "麻豆传媒": "Madou Media",
      "自拍流出": "Aficionados",
      "探花": "Vídeos de citas",
      "现代": "Moderno",
      "都市": "Urbano",
      "熟女": "Maduras"
    },
    "ru": {
      "肉视频": "RouVideo",
      "肉视频短剧": "Мини-сериалы RouVideo",
      "成人视频库，支持分类、搜索与原生 HLS 播放": "Видео для взрослых с категориями, поиском и встроенным HLS-плеером",
      "AI短剧，支持推荐、搜索和分集播放": "ИИ-мини-сериалы с рекомендациями, поиском и просмотром по сериям",
      "国产AV": "Китайское AV",
      "麻豆传媒": "Madou Media",
      "自拍流出": "Любительское",
      "探花": "Видео знакомств",
      "现代": "Современность",
      "都市": "Город",
      "熟女": "Зрелые"
    },
    "ar": {
      "肉视频": "RouVideo",
      "肉视频短剧": "مسلسلات RouVideo القصيرة",
      "成人视频库，支持分类、搜索与原生 HLS 播放": "مكتبة فيديو للبالغين مع تصنيفات وبحث وتشغيل HLS مدمج",
      "AI短剧，支持推荐、搜索和分集播放": "مسلسلات قصيرة بالذكاء الاصطناعي مع توصيات وبحث وحلقات",
      "国产AV": "أفلام صينية للبالغين",
      "麻豆传媒": "Madou Media",
      "自拍流出": "هواة",
      "探花": "فيديوهات مواعدة",
      "现代": "حديث",
      "都市": "حضري",
      "熟女": "ناضجات"
    }
  },
  key: 'rouvideo-drama', name: '肉视频短剧', version: '0.0.4', minAppVersion: '0.9.2', type: 'video', category: 'aiDrama', color: '#B58CFF',
  description: 'AI短剧，支持推荐、搜索和分集播放', homepage: 'https://rou.video/series', domains: ['rou.video'], language: 'zh',
  linkPatterns: ['rou\\.video/s/([a-z0-9]+)(?:[/?#]|$)'], idPattern: '^[a-z0-9]{10,40}$',
  imageNetwork: {mode: 'browser', origin: 'https://rou.video', domains: ['v.rn252.xyz']}, imageHeaders: {Referer: 'https://rou.video/'},
  media: {mode: 'native', scope: 'session', origin: 'https://rou.video'}, network: {mode: 'native', vpnHint: true},
  defaultFeed: 'recommend', searchHint: '搜索作品名或标签', feeds: [
    {key: 'recommend', label: '推荐'}, {key: 'latest', label: '最新'},
    {key: 'category', label: '分类', options: [{key: 'category', label: '标签', type: 'select', default: 'AI短劇', values: [{value: 'AI短劇', label: 'AI短剧'}, {value: '現代', label: '现代'}, {value: '都市', label: '都市'}, {value: '熟女', label: '熟女'}]}]},
  ],
  BASE: 'https://rou.video',
  id(value) { const id = String(value || ''); if (!/^[a-z0-9]{10,40}$/.test(id)) throw Park.error('NOT_FOUND', 'AI短剧作品或分集不存在'); return id; },
  page(value) { const page = value == null ? 1 : Number(value); if (!Number.isSafeInteger(page) || page < 1 || page > 100000) throw Park.error('CONFIG', 'AI短剧列表选项无效'); return page; },
  // 图片 CDN 会更换主机，只要求是公网 HTTPS 地址。
  absolute(value) { if (typeof value !== 'string' || !value) return ''; try { const u = new URL(value.trim(), this.BASE); return Park.url.parse(u.href, this.BASE, [u.hostname])?.href || ''; } catch (_) { return ''; } },
  // 解析 TanStack Router 流式水合脚本（$_TSR.router）中的序列化 loaderData，不使用 eval/Function。
  parseTsr(html) {
    if (typeof html !== 'string' || !html) return null;
    const doc = Park.html.parse(html);
    let sc = '';
    for (const node of doc.querySelectorAll('script[data-tsr-stream-part]')) {
      const text = node.textContent || '';
      if (text.includes('$_TSR.router=')) { sc = text; break; }
    }
    if (!sc) return null;
    let i = sc.indexOf('$R[0]=');
    if (i < 0) return null;
    const R = [], len = sc.length;
    const skip = () => { while (i < len && (sc[i] === ' ' || sc[i] === '\n' || sc[i] === '\r' || sc[i] === '\t')) i++; };
    const parseStr = () => {
      let j = i + 1;
      while (j < len) {
        if (sc[j] === '\\') { j += 2; continue; }
        if (sc[j] === '"') { const s = JSON.parse(sc.slice(i, j + 1)); i = j + 1; return s; }
        j++;
      }
      throw new Error('Unterminated string');
    };
    const parseObj = obj => {
      i++; skip();
      while (i < len && sc[i] !== '}') {
        skip();
        let key;
        if (sc[i] === '"') key = parseStr();
        else {
          const start = i;
          while (i < len && /[A-Za-z0-9_$]/.test(sc[i])) i++;
          if (i === start) throw new Error('Bad key');
          key = sc.slice(start, i);
        }
        skip();
        if (sc[i] !== ':') throw new Error('Expected :');
        i++;
        obj[key] = parseVal();
        skip();
        if (sc[i] === ',') i++;
      }
      if (sc[i] === '}') i++;
      return obj;
    };
    const parseArr = arr => {
      i++; skip();
      while (i < len && sc[i] !== ']') {
        arr.push(parseVal());
        skip();
        if (sc[i] === ',') i++;
      }
      if (sc[i] === ']') i++;
      return arr;
    };
    const parseVal = () => {
      skip();
      if (sc.startsWith('$R[', i)) {
        i += 3;
        const close = sc.indexOf(']', i);
        if (close < 0) throw new Error('Bad ref');
        const idx = Number(sc.slice(i, close));
        i = close + 1; skip();
        if (sc[i] === '=') {
          i++; skip();
          if (sc[i] === '{') { const obj = {}; R[idx] = obj; return parseObj(obj); }
          if (sc[i] === '[') { const arr = []; R[idx] = arr; return parseArr(arr); }
          const v = parseVal(); R[idx] = v; return v;
        }
        return R[idx];
      }
      const ch = sc[i];
      if (ch === '{') return parseObj({});
      if (ch === '[') return parseArr([]);
      if (ch === '"') return parseStr();
      if (ch === '!') { i++; return !parseVal(); }
      if (sc.startsWith('null', i)) { i += 4; return null; }
      if (sc.startsWith('true', i)) { i += 4; return true; }
      if (sc.startsWith('false', i)) { i += 5; return false; }
      if (sc.startsWith('undefined', i)) { i += 9; return undefined; }
      if (sc.startsWith('void 0', i)) { i += 6; return undefined; }
      if (sc.startsWith('NaN', i)) { i += 3; return NaN; }
      if (sc.startsWith('Infinity', i)) { i += 8; return Infinity; }
      if (sc.startsWith('-Infinity', i)) { i += 9; return -Infinity; }
      if (sc.startsWith('new Date(', i)) {
        i += 9; const arg = parseVal(); skip();
        if (sc[i] === ')') i++;
        return new Date(arg).toISOString();
      }
      const m = /^-?(?:0|[1-9]\d*)(?:\.\d+)?(?:[eE][+-]?\d+)?/.exec(sc.slice(i, i + 40));
      if (m) { i += m[0].length; return Number(m[0]); }
      throw new Error('Unexpected token');
    };
    try {
      const root = parseVal();
      const matches = Array.isArray(root?.matches) ? root.matches : [];
      for (let k = matches.length - 1; k >= 0; k--) {
        const m = matches[k];
        if (m && m.l && typeof m.l === 'object' && m.i !== '__root__#') return m.l;
      }
      return null;
    } catch (_) { return null; }
  },
  async loader(path, params, detail = false) {
    const r = await this.http.get(this.BASE + path, {params, headers: {Referer: this.BASE + '/'}});
    if (r.status === 404) throw Park.error('NOT_FOUND', 'AI短剧作品或分集不存在');
    if (!r.ok) throw Park.error('HTTP', 'AI短剧请求失败', {status: r.status});
    Park.url.response(this, r, this.BASE + path);
    const data = this.parseTsr(r.body);
    if (!data) throw Park.error('PARSE', detail ? 'AI短剧详情解析失败' : 'AI短剧列表解析失败');
    return data;
  },
  cards(lists) {
    const out = [], seen = new Set();
    for (const list of lists) {
      if (!Array.isArray(list)) continue;
      for (const item of list) {
        const id = String(item?.id || ''), title = String(item?.name || '').trim();
        const cover = this.absolute(item?.coverImageUrl);
        const tags = Array.isArray(item?.tags) ? item.tags : [];
        if (!/^[a-z0-9]{10,40}$/.test(id) || !title || !cover || !tags.includes('AI短劇') || seen.has(id)) continue;
        seen.add(id);
        out.push({id, title, cover, coverAspect: 3 / 4, url: this.BASE + '/s/' + id});
      }
    }
    return out;
  },
  pageInfo(data, page) {
    const total = Number(data?.totalPage);
    const totalPages = Number.isSafeInteger(total) && total >= 1 ? Math.max(page, total) : page;
    return {page, totalPages, hasNext: totalPages > page};
  },
  async feed(key, req = {}) {
    const page = this.page(req.page), options = req.options || {};
    if (key === 'recommend' && page > 1) return {items: [], page, totalPages: 1, hasNext: false};
    if (!['recommend', 'latest', 'category'].includes(key)) throw Park.error('CONFIG', 'AI短剧列表选项无效');
    const params = {tag: 'AI短劇', page};
    if (key === 'category') { const tag = String(options.category || 'AI短劇'); if (!this.feeds[2].options[0].values.some(v => v.value === tag)) throw Park.error('CONFIG', 'AI短剧列表选项无效'); params.tag = tag; }
    const data = await this.loader(key === 'recommend' ? '/home' : '/series', key === 'recommend' ? undefined : params);
    const items = key === 'recommend'
      ? this.cards([data.heroRanking, data.rankedSeries, data.freshSeries])
      : this.cards([data.list]);
    if (!items.length && page === 1) throw Park.error('PARSE', 'AI短剧列表解析失败');
    return {...(key === 'recommend' ? {page, totalPages: 1, hasNext: false} : this.pageInfo(data, page)), items};
  },
  async search(req = {}) {
    const keyword = String(req.keyword || '').trim(), page = this.page(req.page);
    if (!keyword) return {items: [], page, totalPages: 0, hasNext: false};
    const data = await this.loader('/search', {q: keyword, tab: 'series', page});
    return {...this.pageInfo(data, page), items: this.cards([data.seriesList])};
  },
  async detail(value) {
    const id = this.id(value), data = await this.loader('/s/' + id, undefined, true), s = data?.series;
    const title = String(s?.name || '').trim(), cover = this.absolute(s?.coverImageUrl);
    if (!title || !cover || !Array.isArray(data?.episodes)) throw Park.error('PARSE', 'AI短剧详情解析失败');
    const chapters = [], seen = new Set();
    for (const ep of data.episodes) {
      const epId = String(ep?.id || ''), order = Number(ep?.episode);
      if (!/^[a-z0-9]{10,40}$/.test(epId) || !Number.isSafeInteger(order) || order < 1 || seen.has(epId)) throw Park.error('PARSE', 'AI短剧详情解析失败');
      seen.add(epId);
      chapters.push({id: epId, title: '第' + order + '集', order});
    }
    chapters.sort((a, b) => a.order - b.order);
    if (!chapters.length || chapters.some((c, i) => c.order !== i + 1)) throw Park.error('PARSE', 'AI短剧详情解析失败');
    return {id, title, url: this.BASE + '/s/' + id, cover, coverAspect: 3 / 4, description: String(s?.description || ''), chapters: chapters.map(({id, title}) => ({id, title}))};
  },
  async videos(value, episodeId = '_') {
    const detail = await this.detail(value), chapter = episodeId === '_' ? detail.chapters[0] : detail.chapters.find(c => c.id === String(episodeId));
    if (!chapter) throw Park.error('NOT_FOUND', 'AI短剧作品或分集不存在');
    const id = chapter.id;
    return [{quality: 0, label: '原画', url: this.BASE + '/api/hls/' + id, headers: {Referer: this.BASE + '/v/' + id}, preferred: true, format: 'hls'}];
  },
});
