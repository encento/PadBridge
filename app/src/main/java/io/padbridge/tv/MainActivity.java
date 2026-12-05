package io.padbridge.tv;

import android.app.*; import android.os.*; import android.content.*; import android.graphics.Color; import android.net.Uri; import android.hardware.input.InputManager; import android.view.*; import android.webkit.*; import android.widget.*;
import androidx.webkit.WebViewCompat; import androidx.webkit.WebViewFeature;
import java.io.*; import java.nio.charset.StandardCharsets; import java.util.Collections;

public class MainActivity extends Activity implements InputManager.InputDeviceListener {
 private WebView web; private LinearLayout bar, statusRow; private Button play; private View spacer; private boolean browserHome=false; private EditText url; private TextView status; private final PadState pad=new PadState(); private volatile String snapshot=pad.json(); private int active=-1; private String script; private boolean early, playing=false; private int hatX=0,hatY=0; private final boolean[] dkeys=new boolean[4]; private View custom; private WebChromeClient.CustomViewCallback customCallback; private FrameLayout root;
 // Shared author signature; deliberately not displayed in the UI.
 private static final String AUTHORSHIP="Encento & an unreasonable amount of artificial imagination.";
 private static final String TEST="https://appassets.androidplatform.net/assets/test.html";
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);root=new FrameLayout(this);LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setBackgroundColor(Color.rgb(9,14,24));root.addView(content);setContentView(root);
 web=new WebView(this);web.setId(View.generateViewId());content.addView(web,new LinearLayout.LayoutParams(-1,0,1));web.setBackgroundColor(0xff090e18);web.setFocusable(true);web.setFocusableInTouchMode(true);
 bar=new LinearLayout(this);bar.setOrientation(LinearLayout.HORIZONTAL);bar.setGravity(Gravity.CENTER_VERTICAL);bar.setPadding(dp(24),dp(4),dp(24),dp(18));content.addView(bar,new LinearLayout.LayoutParams(-1,-2));
 // Public edition: a blank browser and an address field, never a preselected service.
 url=new EditText(this);url.setSingleLine(true);url.setHint("https://");url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);url.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);url.setVisibility(View.GONE);bar.addView(url,new LinearLayout.LayoutParams(0,dp(54),1));
 spacer=new View(this);bar.addView(spacer,new LinearLayout.LayoutParams(0,1,1));
 button("Играть",()->{if(browserHome)openBrowserAddress();else showBrowser();});
 play=(Button)bar.getChildAt(2);play.setId(View.generateViewId());web.setNextFocusDownId(play.getId());play.setNextFocusUpId(web.getId());
 // Only remote/keyboard navigation: gamepad input stays with the existing tester.
 web.setOnKeyListener((v,key,event)->{if(TEST.equals(web.getUrl())&&!controller(event.getDevice())&&key==KeyEvent.KEYCODE_DPAD_DOWN){if(event.getAction()==KeyEvent.ACTION_DOWN)play.requestFocus();return true;}return false;});
 statusRow=new LinearLayout(this);statusRow.setOrientation(LinearLayout.HORIZONTAL);statusRow.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);bar.addView(statusRow,new LinearLayout.LayoutParams(0,-2,1));
 status=new TextView(this);status.setVisibility(View.GONE);statusRow.addView(status,new LinearLayout.LayoutParams(0,0));
 // Small decorative author mark. No action until the easter egg is defined.
 ImageView secretMark=new ImageView(this);secretMark.setImageResource(R.drawable.secret_mark);secretMark.setScaleType(ImageView.ScaleType.FIT_CENTER);secretMark.setTag(AUTHORSHIP);secretMark.setFocusable(false);secretMark.setClickable(false);secretMark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);statusRow.addView(secretMark,new LinearLayout.LayoutParams(dp(20),dp(20)));
 WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);s.setUseWideViewPort(true);s.setLoadWithOverviewMode(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setUserAgentString(s.getUserAgentString().replace("; wv","").replace("Version/4.0 ",""));
 CookieManager.getInstance().setAcceptCookie(true);CookieManager.getInstance().setAcceptThirdPartyCookies(web,true);
 script=asset("bridge.js");web.addJavascriptInterface(new Object(){@JavascriptInterface public String snapshot(){return snapshot;}},"PadBridgeNative");
 early=WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT);if(early)WebViewCompat.addDocumentStartJavaScript(web,script,Collections.singleton("*"));
 web.setWebViewClient(new WebViewClient(){@Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){if(TEST.equals(r.getUrl().toString()))return new WebResourceResponse("text/html","UTF-8",new ByteArrayInputStream(asset("test.html").getBytes(StandardCharsets.UTF_8)));return null;} @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !"https".equalsIgnoreCase(r.getUrl().getScheme());} @Override public void onPageFinished(WebView v,String u){if(!early)v.evaluateJavascript(script,null);}});
 web.setWebChromeClient(new WebChromeClient(){@Override public void onShowCustomView(View v,CustomViewCallback cb){if(custom!=null){cb.onCustomViewHidden();return;}custom=v;customCallback=cb;root.addView(v,new FrameLayout.LayoutParams(-1,-1));setPlaying(true);} @Override public void onHideCustomView(){if(custom!=null){root.removeView(custom);custom=null;customCallback.onCustomViewHidden();customCallback=null;}}});
 url.setOnEditorActionListener((v,a,e)->{if(browserHome)openBrowserAddress();return true;});((InputManager)getSystemService(INPUT_SERVICE)).registerInputDeviceListener(this,null);test();refresh();}
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private android.graphics.drawable.GradientDrawable panel(int color,int border){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(10));d.setStroke(dp(1),border);return d;}
 private void button(String t,Runnable r){Button b=new Button(this);b.setText(t);b.setAllCaps(false);b.setTextSize(20);b.setMinHeight(dp(54));b.setMinimumHeight(dp(54));b.setPadding(dp(20),0,dp(20),0);b.setTextColor(0xff09221f);b.setFocusable(true);android.graphics.drawable.StateListDrawable bg=new android.graphics.drawable.StateListDrawable();bg.addState(new int[]{android.R.attr.state_focused},panel(0xffb3fff0,0xffffffff));bg.addState(new int[]{},panel(0xff67e7d0,0xff67e7d0));b.setBackground(bg);bar.addView(b,new LinearLayout.LayoutParams(dp(260),dp(54)));b.setOnClickListener(v->r.run());}
 private void showBrowser(){
  browserHome=true;setPlaying(false);url.setText("");url.setVisibility(View.VISIBLE);spacer.setVisibility(View.GONE);statusRow.setVisibility(View.GONE);play.setText("Открыть");web.loadUrl("about:blank");url.requestFocus();
 }
 private void openBrowserAddress(){
  String address=url.getText().toString().trim();
  if(address.isEmpty()){url.requestFocus();return;}
  if(!address.contains("://"))address="https://"+address;
  Uri target=Uri.parse(address);
  if(!"https".equalsIgnoreCase(target.getScheme())||target.getHost()==null){Toast.makeText(this,"Нужен HTTPS-адрес",Toast.LENGTH_LONG).show();return;}
  url.setText(address);
  ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(url.getWindowToken(),0);
  // Preserve the existing external Chromium/Chrome preference and WebView fallback.
  for(String pkg:new String[]{"org.chromium.chrome","com.android.chrome"}){
   Intent intent=new Intent(Intent.ACTION_VIEW,target);intent.addCategory(Intent.CATEGORY_BROWSABLE);intent.setPackage(pkg);
   try{startActivity(intent);return;}catch(ActivityNotFoundException ignored){}
  }
  open();setPlaying(true);
 }
 private String asset(String name){try(InputStream in=getAssets().open(name);ByteArrayOutputStream o=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)o.write(b,0,n);return o.toString("UTF-8");}catch(IOException e){return "";}}
 private void open(){String u=url.getText().toString().trim();if(!u.contains("://"))u="https://"+u;Uri uri=Uri.parse(u);if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null){Toast.makeText(this,"Нужен HTTPS-адрес",Toast.LENGTH_LONG).show();return;}getPreferences(0).edit().putString("url",u).apply();web.loadUrl(u);((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(url.getWindowToken(),0);web.requestFocus();}
 private void chooseBrowser(){
  String raw=url.getText().toString().trim();
  if(raw.isEmpty()){Toast.makeText(this,"Введите HTTPS-адрес",Toast.LENGTH_LONG).show();return;}
  if(!raw.contains("://"))raw="https://"+raw;
  Uri uri=Uri.parse(raw);
  if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getHost()==null){Toast.makeText(this,"Нужен HTTPS-адрес",Toast.LENGTH_LONG).show();return;}
  final String address=raw;
  new AlertDialog.Builder(this).setTitle("Полноценный браузер").setItems(new String[]{"Google Chrome (установленный)","Chromium (отдельная сборка)","Диагностика в Chrome", "Диагностика в Chromium"},(dialog,which)->{
   String pkg=(which==0||which==2)?"com.android.chrome":"org.chromium.chrome";
   String target=which>=2?"https://hardwaretester.com/gamepad":address;
   Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse(target));intent.addCategory(Intent.CATEGORY_BROWSABLE);intent.setPackage(pkg);
   try{getPreferences(0).edit().putString("url",address).apply();startActivity(intent);}catch(ActivityNotFoundException ex){new AlertDialog.Builder(this).setTitle("Браузер не установлен").setMessage("Установите выбранный браузер на телевизор. Внешний браузер использует собственный Gamepad API, без JavaScript-моста PadBridge.").setPositiveButton("OK",null).show();}
  }).setNegativeButton("Отмена",null).show();
 }
 private void test(){browserHome=false;url.setVisibility(View.GONE);spacer.setVisibility(View.VISIBLE);play.setText("Играть");setPlaying(false);web.loadUrl(TEST);web.requestFocus();}
 private void setPlaying(boolean p){playing=p;bar.setVisibility(p?View.GONE:View.VISIBLE);statusRow.setVisibility(p||browserHome?View.GONE:View.VISIBLE);getWindow().getDecorView().setSystemUiVisibility(p?5894:0);web.requestFocus();}
 @Override public void onBackPressed(){if(custom!=null){root.removeView(custom);custom=null;customCallback.onCustomViewHidden();customCallback=null;setPlaying(false);}else if(playing||browserHome)test();else if(web.canGoBack())web.goBack();else super.onBackPressed();}
 private boolean controller(InputDevice d){return d!=null&&((d.getSources()&InputDevice.SOURCE_GAMEPAD)==InputDevice.SOURCE_GAMEPAD||(d.getSources()&InputDevice.SOURCE_JOYSTICK)==InputDevice.SOURCE_JOYSTICK);}
 private boolean claim(InputDevice d){if(!controller(d))return false;if(active!=-1&&active!=d.getId())return false;if(active==-1){active=d.getId();pad.clear();pad.connected=true;pad.name=d.getName();}return true;}
 private void refresh(){pad.sequence++;snapshot=pad.json();InputDevice d=InputDevice.getDevice(active);status.setText((d==null?"Нажмите кнопку на геймпаде":d.getName()+"  |  LT "+Math.round(pad.buttons[6]*100)+"%  RT "+Math.round(pad.buttons[7]*100)+"%")+"  |  "+(early?"ранняя инъекция":"старый WebView: поздняя инъекция"));}
 private float axis(MotionEvent e,int a){InputDevice.MotionRange r=range(e,a);return r==null?0:PadState.axis(e.getAxisValue(a),r.getFlat());}
 private InputDevice.MotionRange range(MotionEvent e,int a){InputDevice.MotionRange r=e.getDevice().getMotionRange(a,e.getSource());return r==null?e.getDevice().getMotionRange(a):r;}
 private boolean has(MotionEvent e,int a){return range(e,a)!=null;}
 private float trig(MotionEvent e,int a,int fallback){if(!has(e,a))a=fallback;InputDevice.MotionRange r=range(e,a);return r==null?-1:PadState.trigger(e.getAxisValue(a),r.getMin(),r.getMax());}
 private void dpad(){pad.buttons[12]=(dkeys[0]||hatY<0)?1:0;pad.buttons[13]=(dkeys[1]||hatY>0)?1:0;pad.buttons[14]=(dkeys[2]||hatX<0)?1:0;pad.buttons[15]=(dkeys[3]||hatX>0)?1:0;}
 @Override public boolean dispatchGenericMotionEvent(MotionEvent e){if((e.getSource()&InputDevice.SOURCE_JOYSTICK)==InputDevice.SOURCE_JOYSTICK&&e.getAction()==MotionEvent.ACTION_MOVE&&claim(e.getDevice())){pad.axes[0]=axis(e,MotionEvent.AXIS_X);pad.axes[1]=axis(e,MotionEvent.AXIS_Y);pad.axes[2]=axis(e,has(e,MotionEvent.AXIS_Z)?MotionEvent.AXIS_Z:MotionEvent.AXIS_RX);pad.axes[3]=axis(e,has(e,MotionEvent.AXIS_RZ)?MotionEvent.AXIS_RZ:MotionEvent.AXIS_RY);float l=trig(e,MotionEvent.AXIS_LTRIGGER,MotionEvent.AXIS_BRAKE),r=trig(e,MotionEvent.AXIS_RTRIGGER,MotionEvent.AXIS_GAS);if(l>=0)pad.buttons[6]=l;if(r>=0)pad.buttons[7]=r;hatX=Math.round(axis(e,MotionEvent.AXIS_HAT_X));hatY=Math.round(axis(e,MotionEvent.AXIS_HAT_Y));dpad();refresh();return true;}return super.dispatchGenericMotionEvent(e);}
 private int index(int k){switch(k){case KeyEvent.KEYCODE_BUTTON_A:return 0;case KeyEvent.KEYCODE_BUTTON_B:return 1;case KeyEvent.KEYCODE_BUTTON_X:return 2;case KeyEvent.KEYCODE_BUTTON_Y:return 3;case KeyEvent.KEYCODE_BUTTON_L1:return 4;case KeyEvent.KEYCODE_BUTTON_R1:return 5;case KeyEvent.KEYCODE_BUTTON_L2:return 6;case KeyEvent.KEYCODE_BUTTON_R2:return 7;case KeyEvent.KEYCODE_BUTTON_SELECT:return 8;case KeyEvent.KEYCODE_BUTTON_START:return 9;case KeyEvent.KEYCODE_BUTTON_THUMBL:return 10;case KeyEvent.KEYCODE_BUTTON_THUMBR:return 11;case KeyEvent.KEYCODE_DPAD_UP:return 12;case KeyEvent.KEYCODE_DPAD_DOWN:return 13;case KeyEvent.KEYCODE_DPAD_LEFT:return 14;case KeyEvent.KEYCODE_DPAD_RIGHT:return 15;case KeyEvent.KEYCODE_BUTTON_MODE:return 16;default:return -1;}}
 private boolean analogTrigger(InputDevice d,int i){return d.getMotionRange(i==6?MotionEvent.AXIS_LTRIGGER:MotionEvent.AXIS_RTRIGGER)!=null||d.getMotionRange(i==6?MotionEvent.AXIS_BRAKE:MotionEvent.AXIS_GAS)!=null;}
 @Override public boolean dispatchKeyEvent(KeyEvent e){int i=index(e.getKeyCode());if(i>=0&&claim(e.getDevice())){boolean down=e.getAction()==KeyEvent.ACTION_DOWN;if(i>=12&&i<=15){dkeys[i-12]=down;dpad();}else if((i!=6&&i!=7)||!analogTrigger(e.getDevice(),i))pad.buttons[i]=down?1:0;refresh();if(playing || (web.hasFocus() && TEST.equals(web.getUrl())))return true;}return super.dispatchKeyEvent(e);}
 private void reset(){active=-1;hatX=hatY=0;java.util.Arrays.fill(dkeys,false);pad.clear();refresh();}
 @Override public void onInputDeviceAdded(int id){} @Override public void onInputDeviceChanged(int id){if(id==active)reset();} @Override public void onInputDeviceRemoved(int id){if(id==active)reset();}
 @Override protected void onPause(){super.onPause();if(active!=-1)reset();web.onPause();} @Override protected void onResume(){super.onResume();if(web!=null)web.onResume();}
 @Override protected void onDestroy(){((InputManager)getSystemService(INPUT_SERVICE)).unregisterInputDeviceListener(this);web.destroy();super.onDestroy();}
}
