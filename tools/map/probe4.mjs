import { readFileSync, writeFileSync } from 'node:fs';
const M = JSON.parse(readFileSync('C:/Users/akash/EchoClient-26.3/tools/map/members-26.3.json', 'utf8'));
const dump = (fq, out) => {
  const c = M[fq];
  if (!c) { console.log(fq, 'MISSING'); return; }
  if (out) {
    writeFileSync(out, c.methods.map(x => `${x[0]}(${x[1]}) -> ${x[2]}`).join('\n') + '\n\nFIELDS:\n' + c.fields.map(f => f[0] + ' : ' + f[1]).join('\n'));
    console.log(fq, 'dumped to', out, c.methods.length, 'methods');
  } else {
    console.log('==', fq);
    for (const x of c.methods) console.log('  ' + x[0] + '(' + x[1] + ') -> ' + x[2]);
    for (const f of c.fields) console.log('  FIELD ' + f[0] + ' : ' + f[1]);
  }
};
dump('net.minecraft.client.input.KeyEvent');
dump('net.minecraft.client.input.CharacterEvent');
dump('net.minecraft.resources.Identifier');
dump('net.minecraft.client.renderer.GameRenderer');
dump('net.minecraft.client.gui.Gui');
