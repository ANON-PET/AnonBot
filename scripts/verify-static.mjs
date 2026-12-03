import { readFileSync, readdirSync, statSync } from 'node:fs'
import { basename, dirname, extname, join, relative, resolve } from 'node:path'
import { spawnSync } from 'node:child_process'
import { fileURLToPath } from 'node:url'

const projectRoot = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const failures = []

function filesUnder(directory) {
  const result = []
  for (const entry of readdirSync(directory)) {
    if (['.git', 'dist', 'node_modules', 'target'].includes(entry)) continue
    const path = join(directory, entry)
    if (statSync(path).isDirectory()) result.push(...filesUnder(path))
    else result.push(path)
  }
  return result
}

function record(condition, label, details) {
  console.log(`${condition ? 'PASS' : 'FAIL'}  ${label} — ${details}`)
  if (!condition) failures.push(label)
}

function run(label, command, args, cwd) {
  console.log(`\n[${label}]`)
  const result = spawnSync(command, args, {
    cwd,
    stdio: 'inherit',
    shell: process.platform === 'win32',
  })
  record(result.status === 0, label, `exit ${result.status ?? 'unavailable'}`)
}

const backendFiles = filesUnder(join(projectRoot, 'backend', 'src', 'main', 'scala'))
const routeFiles = backendFiles.filter((path) => path.includes(`${join('', 'routes')}`))
const backendMessages = new Set()

for (const path of routeFiles) {
  const source = readFileSync(path, 'utf8')
  for (const match of source.matchAll(/classOf\[([A-Za-z0-9]+Message)\]/g)) {
    backendMessages.add(match[1])
  }
}

const frontendApiFiles = filesUnder(join(projectRoot, 'frontend', 'src', 'apis'))
  .filter((path) => path.endsWith('Message.ts') && !path.includes(`${join('', 'shared')}`))
const frontendMessages = new Set(
  frontendApiFiles.map((path) => basename(path, '.ts')),
)

const backendOnly = [...backendMessages].filter((name) => !frontendMessages.has(name))
const frontendOnly = [...frontendMessages].filter((name) => !backendMessages.has(name))
record(
  backendOnly.length === 0 && frontendOnly.length === 0,
  'Public API alignment',
  `${backendMessages.size} backend / ${frontendMessages.size} frontend; backend-only=${backendOnly.join(',') || 'none'}; frontend-only=${frontendOnly.join(',') || 'none'}`,
)
record(
  backendMessages.size === 56,
  'Public API count',
  `${backendMessages.size} registered Message routes`,
)

const tableInitializers = backendFiles.filter(
  (path) => path.endsWith('TableInitializer.scala') && basename(path) !== 'DatabaseInitializer.scala',
)
record(
  tableInitializers.length === 19,
  'Table initializer count',
  `${tableInitializers.length} table initializers`,
)

const scanExtensions = new Set(['.scala', '.ts', '.tsx', '.mjs', '.json', '.md', '.txt'])
const scanFiles = filesUnder(projectRoot).filter((path) => scanExtensions.has(extname(path)))
const secretPatterns = [
  /sk-[A-Za-z0-9_-]{20,}/,
  /-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----/,
  /jdbc:postgresql:\/\/[^\s]+\?[^\s]*(?:password|user)=/i,
  /Bearer\s+[A-Za-z0-9._~-]{20,}/,
]
const secretHits = []

for (const path of scanFiles) {
  const source = readFileSync(path, 'utf8')
  if (secretPatterns.some((pattern) => pattern.test(source))) {
    secretHits.push(relative(projectRoot, path))
  }
}
record(
  secretHits.length === 0,
  'Secret-shaped source scan',
  secretHits.length === 0 ? 'no candidate files' : secretHits.join(', '),
)

run('Scala compile and protocol tests', 'sbt', ['test'], projectRoot)
run('TypeScript check', 'npm', ['run', 'typecheck'], join(projectRoot, 'frontend'))
run('Frontend production build', 'npm', ['run', 'build'], join(projectRoot, 'frontend'))

if (failures.length > 0) {
  console.error(`\nStatic verification failed: ${failures.join(', ')}`)
  process.exit(1)
}

console.log('\nStatic verification passed.')
