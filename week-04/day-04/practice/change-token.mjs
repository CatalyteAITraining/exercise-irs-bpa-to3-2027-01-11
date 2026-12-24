// Supplied. Prints robin's token with another role written into it: node change-token.mjs
// The signature is left as it was. You don't need to read this file.
import { execFileSync } from 'node:child_process';
import { join } from 'node:path';

const helper = join(import.meta.dirname, '../../sign-in/token.mjs');
let token;
try {
  token = execFileSync('node', [helper, 'robin'], { encoding: 'utf8', stdio: ['ignore', 'pipe', 'inherit'] }).trim();
} catch {
  process.exit(1);
}
const [header, content, signature] = token.split('.');
const changed = Buffer.from(content, 'base64url').toString().replace('"WORKER"', '"SUPERVISOR"');
console.log([header, Buffer.from(changed).toString('base64url'), signature].join('.'));
