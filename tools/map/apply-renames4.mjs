import { readFileSync, writeFileSync } from 'node:fs';
const p = 'C:/Users/akash/EchoClient-26.3/src/main/java/dev/dov/hack/echo/client/mixin/TextRendererMixin.java';
let t = readFileSync(p, 'utf8');
const pairs = [
  ['prepare(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;', 'prepareText(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;'],
  ['prepare(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;', 'prepareText(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;'],
  ['getWidth(Ljava/lang/String;)I', 'width(Ljava/lang/String;)I'],
  ['getWidth(Lnet/minecraft/network/chat/FormattedText;)I', 'width(Lnet/minecraft/network/chat/FormattedText;)I'],
  ['getWidth(Lnet/minecraft/util/FormattedCharSequence;)I', 'width(Lnet/minecraft/util/FormattedCharSequence;)I'],
];
for (const [o, n] of pairs) {
  const c = t.split(o).length - 1;
  t = t.split(o).join(n);
  console.log(c, o.slice(0, 50));
}
writeFileSync(p, t);
