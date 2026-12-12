// every badge in src/assets, keyed by file name without extension (e.g. "MockTest")
const images = import.meta.glob('../../assets/*.{png,svg}', { eager: true, import: 'default' });

const byName = Object.fromEntries(
    Object.entries(images).map(([path, url]) => [path.split('/').pop().replace(/\.(png|svg)$/, ''), url])
);

/** URL of the exam's badge, or null when the exam has none. */
export default function examImage(examName) {
    return byName[examName] || null;
}
