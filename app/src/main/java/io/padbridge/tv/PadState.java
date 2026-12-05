package io.padbridge.tv;
import java.util.Arrays;
final class PadState {
 final float[] axes=new float[4], buttons=new float[17];
 boolean connected=false; long sequence=0; String name="";
 void clear(){Arrays.fill(axes,0);Arrays.fill(buttons,0);connected=false;name="";sequence++;}
 static float clamp(float x,float min,float max){return Math.max(min,Math.min(max,x));}
 static float axis(float x,float flat){return Math.abs(x)<=flat?0:clamp(x,-1,1);}
 static float trigger(float x,float min,float max){return max>min?clamp((x-min)/(max-min),0,1):0;}
 static String quote(String s){StringBuilder b=new StringBuilder("\"");for(char c:s.toCharArray()){if(c=='"'||c=='\\')b.append('\\').append(c);else if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}return b.append('"').toString();}
 String json(){return "{\"connected\":"+connected+",\"name\":"+quote(name)+",\"sequence\":"+sequence+",\"axes\":"+Arrays.toString(axes)+",\"buttons\":"+Arrays.toString(buttons)+"}";}
}
