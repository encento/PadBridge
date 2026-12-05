#!/usr/bin/env python3
"""Experimental browser-level F11/remote Menu patch. Does not alter gamepad mapping."""
from pathlib import Path
import sys
root=Path(sys.argv[1]); f=root/'chrome/android/java/src/org/chromium/chrome/browser/ChromeTabbedActivity.java'
s=f.read_text(); marker='// PADBRIDGE_TV_FULLSCREEN'
if marker in s:
    print('Fullscreen patch already present'); sys.exit(0)
anchor='public boolean dispatchKeyEvent(KeyEvent event) {'
if s.count(anchor)!=1 or 'getActivityTab()' not in s or 'getFullscreenManager()' not in s:
    sys.exit('Unsupported upstream layout: review fullscreen patch; no files changed')
# Verify relevant upstream APIs before editing.
tab=root/'chrome/android/java/src/org/chromium/chrome/browser/tab/Tab.java'
if not tab.exists() or 'enterFullscreenMode(FullscreenOptions options)' not in tab.read_text():
    sys.exit('Tab fullscreen API changed: review patch')
opts=list((root/'chrome').rglob('FullscreenOptions.java'))
if len(opts)!=1: sys.exit('Cannot resolve FullscreenOptions; review patch')
import re
opt=opts[0].read_text(); pkg=re.search(r'package\s+([\w.]+);',opt)
if not pkg: sys.exit('No FullscreenOptions package')
# Constructor varies across revisions. Use only a verified boolean/boolean/(optional display id) signature.
m=re.search(r'public\s+FullscreenOptions\s*\(([^)]*)\)',opt,re.S)
if not m: sys.exit('FullscreenOptions constructor changed')
params=m.group(1).split(','); types=[re.findall(r'\b(boolean|int|long)\b',x) for x in params]
if types==[['boolean'],['boolean']]: args='false, false'
elif types in ([['boolean'],['boolean'],['long']],[['boolean'],['boolean'],['int']]): args='false, false, getWindowManager().getDefaultDisplay().getDisplayId()'
else: sys.exit('FullscreenOptions constructor changed; review patch')
body='''
        // PADBRIDGE_TV_FULLSCREEN
        // Encento & an unreasonable amount of artificial imagination.
        // F11 or remote MENU. Never consume a gamepad's own menu button.
        if ((event.getKeyCode() == KeyEvent.KEYCODE_F11
                    || (event.getKeyCode() == KeyEvent.KEYCODE_MENU
                        && (event.getSource() & android.view.InputDevice.SOURCE_GAMEPAD)
                            != android.view.InputDevice.SOURCE_GAMEPAD))
                && mUiWithNativeInitialized) {
            var tab = getActivityTab();
            if (tab != null && tab.getWebContents() != null) {
                if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                    if (getFullscreenManager().getPersistentFullscreenMode()) {
                        tab.exitFullscreenMode();
                    } else {
                        tab.enterFullscreenMode(new OPTIONS(ARGS));
                    }
                }
                return true;
            }
        }
'''.replace('OPTIONS',pkg.group(1)+'.FullscreenOptions').replace('ARGS',args)
f.write_text(s.replace(anchor,anchor+body,1)); print('Applied experimental PadBridge fullscreen patch')
