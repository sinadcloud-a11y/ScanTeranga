import { execFileSync } from 'node:child_process';
import { existsSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const upstream = path.join(root, 'vendor', 'haruneko');
const patch = path.join(root, 'patches', 'haruneko-android.patch');

function run(command, args, cwd) {
    execFileSync(command, args, { cwd, stdio: 'inherit' });
}

function checkPatch(args) {
    try {
        execFileSync('git', args, { cwd: upstream, stdio: 'ignore' });
        return true;
    } catch {
        return false;
    }
}

run('git', ['submodule', 'update', '--init', '--recursive', 'vendor/haruneko'], root);

if (!existsSync(path.join(upstream, 'node_modules', '.bin', 'vite'))) {
    run('npm', ['install', '--workspace=web', '--include-workspace-root=false', '--ignore-scripts'], upstream);
}

if (!checkPatch(['apply', '--reverse', '--check', patch])) {
    run('git', ['apply', '--check', patch], upstream);
    run('git', ['apply', patch], upstream);
}

run('npm', ['run', 'build', '--workspace', 'web'], upstream);
