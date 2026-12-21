import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const read = (relative) => JSON.parse(readFileSync(join(root, relative), 'utf8'));
const main = read('assets/i18n/ru.json');
const web = read('clients/web/apps/web/src/locales/ru.json');
const windows = read('clients/windows/locales/ru.json');
const placeholders = (value) => [...value.matchAll(/\{\w+\}/g)].map((match) => match[0]).sort();
let passed = 0;
let failed = 0;
function test(name, body) {
  try {
    body();
    passed += 1;
    console.log(`ok - ${name}`);
  } catch (error) {
    failed += 1;
    console.error(`not ok - ${name}\n${error.stack}`);
  }
}

test('Russian age confirmations are inclusive and include the legal caveat on the web', () => {
  assert.equal(main['我已成年，继续'], 'Мне 18 лет или больше — продолжить');
  assert.equal(windows['我已满 18 周岁并进入'], 'Мне 18 лет или больше — войти');
  assert.match(windows['本应用仅面向已满 18 周岁的成年人，请在当地法律允许范围内使用。'], /18 лет и старше/);
  assert.equal(web['我已满18岁并继续'], 'Мне 18 лет или больше — продолжить');
  assert.match(web['本实例包含仅供成年人浏览的内容。收藏、进度与后台任务由整个单用户实例共享；图片反搜上传仅用于本次查询。'], /18 лет/);
  assert.match(web['本实例包含仅供成年人浏览的内容。收藏、进度与后台任务由整个单用户实例共享；图片反搜上传仅用于本次查询。'], /законен/);
});

test('Russian web catalog has no shifted newline fragments', () => {
  for (const [key, value] of Object.entries(web)) {
    assert.doesNotMatch(value, /[\r\n]/, `Unexpected line break in ${JSON.stringify(key)}`);
  }
});

test('Russian network hints do not claim that the user is in mainland China', () => {
  assert.doesNotMatch(main['在中国大陆访问可能需要 VPN 或代理'], /Кита/i);
  assert.doesNotMatch(main['该站点在中国大陆可能需要开启 VPN 或配置代理，请检查网络，或请再等待一段时间'], /Кита/i);
});

test('dynamic Android strings exist in all eight native catalogs', () => {
  for (const language of ['zh-Hans', 'zh-Hant', 'en', 'ja', 'ko', 'es', 'ru', 'ar']) {
    const catalog = read(`assets/i18n/${language}.json`);
    for (const key of ['不支持此操作', '加载中']) {
      assert.equal(typeof catalog[key], 'string', `${language}: missing ${key}`);
      assert.ok(catalog[key].trim(), `${language}: empty ${key}`);
    }
  }
});

test('Russian count messages avoid broken plural agreement', () => {
  const exact = {
    '{value0} 部作品': 'Работ: {value0}',
    '取消收藏 {value0} 部作品？': 'Убрать из избранного? Выбрано работ: {value0}',
    '收藏，{value0} 个新章节': 'В избранном новых глав: {value0}',
    '播放进度 {seconds} 秒': 'Позиция: {seconds} с',
    '{count} 个站点搜索失败': 'Сайтов с ошибкой поиска: {count}',
  };
  for (const [key, value] of Object.entries(exact)) assert.equal(main[key], value);
  assert.equal(windows['取消收藏 {value0} 部作品？'], 'Убрать из избранного? Выбрано работ: {value0}');
});

test('Russian web wording preserves search, blocking and terminology meanings', () => {
  assert.equal(web['作品'], 'Работа');
  assert.match(web['反搜服务'], /обратного поиска изображений/);
  assert.match(web['取消反搜'], /обратный поиск изображений/);
  assert.match(web['屏蔽作品（每行一个source:id）'], /source:id/);
  assert.match(web['屏蔽规则支持title、tag、author和标签命名空间前缀，通配符*和?，以及regex:表达式。列表中可临时显示被屏蔽的原始结果。'], /Правила блокировки/);
  assert.equal(web['该作品命中实例屏蔽词。'], 'Работа скрыта правилом блокировки экземпляра.');
  assert.match(web['请在正文中选择不超过100000字的文字。'], /100 000 знаков/);
  assert.equal(web['导出术语包'], 'Экспортировать пакет терминов');
  assert.equal(web['取消原站收藏'], 'Убрать из избранного на исходном сайте');
});

test('Russian catalogs keep every placeholder from the simplified Chinese source', () => {
  const pairs = [
    ['assets/i18n/zh-Hans.json', 'assets/i18n/ru.json', 1],
    ['clients/web/apps/web/src/locales/zh-Hans.json', 'clients/web/apps/web/src/locales/ru.json', 1],
    ['clients/windows/locales/zh-Hans.json', 'clients/windows/locales/ru.json', 0],
  ];
  for (const [sourcePath, translatedPath, minimumSharedKeys] of pairs) {
    const source = JSON.parse(readFileSync(join(root, sourcePath), 'utf8'));
    const translated = JSON.parse(readFileSync(join(root, translatedPath), 'utf8'));
    let shared = 0;
    for (const [key, value] of Object.entries(source)) {
      if (!Object.hasOwn(translated, key)) continue;
      shared += 1;
      assert.deepEqual(placeholders(translated[key]), placeholders(value), `${translatedPath}: ${key}`);
    }
    assert.ok(shared >= minimumSharedKeys);
  }
});

if (failed) {
  console.error(`${passed} passed, ${failed} failed`);
  process.exitCode = 1;
} else {
  console.log(`${passed} Russian localization checks passed`);
}
