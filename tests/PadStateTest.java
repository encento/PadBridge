package io.padbridge.tv;
public class PadStateTest {
 public static void main(String[] args) {
  PadState p=new PadState();p.connected=true;
  p.buttons[6]=PadState.trigger(255,0,255);p.buttons[7]=PadState.trigger(1,-1,1);
  assert p.buttons[6]==1 && p.buttons[7]==1;
  p.buttons[6]=0.3f;assert p.buttons[7]==1;
  assert PadState.trigger(-1,-1,1)==0;assert PadState.axis(.04f,.05f)==0;
  assert PadState.axis(2,0)==1;assert PadState.axis(-2,0)==-1;
  p.clear();assert !p.connected && p.buttons[6]==0 && p.buttons[7]==0;
  System.out.println("PadState assertions passed");
 }
}
