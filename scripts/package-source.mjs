import { cpSync, existsSync, mkdirSync, writeFileSync } from 'node:fs'
import { basename, dirname, join, resolve } from 'node:path'
import { fileURLToPath } from 'node:url'

const scriptDirectory = dirname(fileURLToPath(import.meta.url))
const projectRoot = resolve(scriptDirectory, '..')
const date = new Date().toISOString().slice(0, 10)
const destination = resolve(
  process.argv[2] ?? join(dirname(projectRoot), `qq-bot-source-${date}`),
)

if (existsSync(destination)) {
  throw new Error(`Refusing to overwrite existing destination: ${destination}`)
}

const rootFiles = [
  'build.sbt',
  'README.md',
  'env.example.txt',
  'Start-AnonBot.cmd',
]

const directoryEntries = [
  'backend/src',
  'docs',
  'frontend/public',
  'frontend/src',
  'scripts',
]

const individualFiles = [
  'project/build.properties',
  'frontend/index.html',
  'frontend/package-lock.json',
  'frontend/package.json',
  'frontend/postcss.config.mjs',
  'frontend/tsconfig.app.json',
  'frontend/tsconfig.json',
  'frontend/tsconfig.node.json',
  'frontend/vite.config.ts',
]

mkdirSync(destination, { recursive: false })

for (const relativePath of [...rootFiles, ...individualFiles]) {
  const source = join(projectRoot, relativePath)
  const target = join(destination, relativePath)
  mkdirSync(dirname(target), { recursive: true })
  cpSync(source, target)
}

for (const relativePath of directoryEntries) {
  const source = join(projectRoot, relativePath)
  const target = join(destination, relativePath)
  mkdirSync(dirname(target), { recursive: true })
  cpSync(source, target, {
    recursive: true,
    filter: (candidate) => {
      const name = basename(candidate)
      return ![
        '.DS_Store',
        '.git',
        '.idea',
        '.vscode',
        'dist',
        'node_modules',
        'target',
      ].includes(name) && !name.endsWith('.tsbuildinfo')
    },
  })
}

writeFileSync(
  join(destination, 'SOURCE_PACKAGE_MANIFEST.txt'),
  [
    'QQ Bot course source package',
    `Created: ${new Date().toISOString()}`,
    '',
    'Excluded: dependency folders, compiler output, editor metadata, logs,',
    'local databases, SnowLuma binaries, and secret configuration.',
    '',
    'Install frontend dependencies with: npm ci',
    'Compile backend with: sbt compile',
    'Run backend protocol tests with: sbt test',
  ].join('\n'),
  'utf8',
)

console.log(`Clean source folder created: ${destination}`)
console.log('Review this folder, then compress this folder itself for submission.')
