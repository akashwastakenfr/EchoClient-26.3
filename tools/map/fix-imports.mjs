import { readFileSync, writeFileSync } from 'node:fs';
const files = [
  'src/main/java/dev/dov/hack/echo/client/utils/placement/FilteredPlacementSearch.java',
  'src/main/java/dev/dov/hack/echo/client/utils/placement/NearestPlacementSearch.java',
];
for (const p of files) {
  let t = readFileSync(p, 'utf8');
  const need = ['java.util.ArrayList', 'java.util.Comparator', 'java.util.List'];
  for (const cls of need) {
    const short = cls.split('.').pop();
    const re = new RegExp('^import ' + cls.replace(/\./g, '\\.') + ';$', 'm');
    if (!re.test(t)) {
      t = t.replace(/^(import java\.util\.[A-Za-z]+;)$/m, 'import ' + cls + ';\n$1');
    }
  }
  writeFileSync(p, t);
}
console.log('imports restored');
