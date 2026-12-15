import java.nio.*;
import java.nio.file.*;

// Original short two-harmonic chimes. Run from the project root to regenerate.
public class Chimes {
    static void wav(String name,double seconds,int... notes)throws Exception{
        int rate=24000, samples=(int)(rate*seconds), len=samples*notes.length*2;
        ByteBuffer b=ByteBuffer.allocate(44+len).order(ByteOrder.LITTLE_ENDIAN);
        b.put("RIFF".getBytes()).putInt(36+len).put("WAVEfmt ".getBytes()).putInt(16)
         .putShort((short)1).putShort((short)1).putInt(rate).putInt(rate*2)
         .putShort((short)2).putShort((short)16).put("data".getBytes()).putInt(len);
        for(int note:notes)for(int i=0;i<samples;i++){
            double u=i/(double)samples,t=i*2*Math.PI*note/rate;
            double envelope=Math.min(1,i/80.)*Math.pow(1-u,1.6);
            b.putShort((short)(13000*envelope*(Math.sin(t)+.19*Math.sin(2*t))));
        }
        Path dir=Files.createDirectories(Path.of("app/src/main/res/raw"));
        Files.write(dir.resolve(name+".wav"),b.array());
    }
    public static void main(String[] args)throws Exception{
        wav("horn",.128,392,494,392);wav("tap",.066,880); wav("oops",.14,370,294);wav("ok",.11,660,988);
        wav("clear",.135,523,659,784,988,1175,1568);
    }
}
