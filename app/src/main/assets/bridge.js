(function(){
 'use strict';
 if(window.__padBridgeInstalled) return;
 window.__padBridgeInstalled=true;
 const nativeGet = typeof navigator.getGamepads==='function' ? navigator.getGamepads.bind(navigator):()=>[];
 let last=0, cached=null, active=false, pad=null, sequence=-1, stamp=0;
 function read(){
   const now=performance.now();
   if(cached && now-last<4) return cached;
   last=now;
   try { cached=JSON.parse(PadBridgeNative.snapshot()); } catch(e){cached={connected:false};}
   return cached;
 }
 function get(){
   const s=read();
   if(!s.connected) return Array.from(nativeGet());
   if(!pad) pad={id:'PadBridge Xbox Controller (STANDARD GAMEPAD)', index:0, mapping:'standard', connected:true, timestamp:0, axes:[0,0,0,0],buttons:Array.from({length:17},()=>({pressed:false,touched:false,value:0})),vibrationActuator:null};
   pad.connected=true; pad.timestamp=nowStamp(s); for(let i=0;i<4;i++)pad.axes[i]=s.axes[i];
   for(let i=0;i<17;i++){const v=s.buttons[i]||0;const b=pad.buttons[i];b.value=v;b.pressed=v>0.5;b.touched=v>0;}
   return [pad,null,null,null];
 }
 function nowStamp(s){if(sequence!==s.sequence){sequence=s.sequence;stamp=performance.now();}return stamp;}
 if(window.addEventListener){for(const type of ["gamepadconnected","gamepaddisconnected"])window.addEventListener(type,e=>{if(e.isTrusted&&read().connected)e.stopImmediatePropagation();},true);}
 try { Object.defineProperty(navigator,'getGamepads',{configurable:true,value:get}); } catch(e){try{navigator.getGamepads=get;}catch(_){} }
 function tick(){
   const s=read();
   if(s.connected!==active){
     active=s.connected;
     const p=active?get()[0]:pad;
     if(p){p.connected=active;let ev;try{ev=new GamepadEvent(active?'gamepadconnected':'gamepaddisconnected',{gamepad:p});}catch(e){ev=new Event(active?'gamepadconnected':'gamepaddisconnected');Object.defineProperty(ev,'gamepad',{value:p});}window.dispatchEvent(ev);}
   }
   requestAnimationFrame(tick);
 }
 requestAnimationFrame(tick);
})();
