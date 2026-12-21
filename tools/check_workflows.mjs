import { readFile, readdir } from 'node:fs/promises';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const workflows = join(root, '.github/workflows');
const failures = [];
let external = 0;

for (const name of (await readdir(workflows)).filter((file) => file.endsWith('.yml')).sort()) {
  const path = join(workflows, name);
  const lines = (await readFile(path, 'utf8')).split(/\r?\n/);
  for (const [index, line] of lines.entries()) {
    const match = line.match(/^\s*-?\s*uses:\s*([^\s#]+)(?:\s+#.*)?$/);
    if (!match || match[1].startsWith('./')) continue;
    external += 1;
    const action = match[1];
    if (!/^[^@\s]+@[0-9a-f]{40}$/.test(action)) {
      failures.push(`.github/workflows/${name}:${index + 1}: external action must be pinned to a full commit SHA (${action})`);
    }
  }
}

if (failures.length) {
  console.error(failures.join('\n'));
  process.exitCode = 1;
} else {
  console.log(`GitHub Actions check passed: ${external} external action references are pinned to full commit SHAs.`);
}
