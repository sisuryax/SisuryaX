package com.sisuryax.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.sisuryax.R
import com.sisuryax.service.MusicBackgroundService
import com.sisuryax.ui.components.AnimatedTungguText
import com.sisuryax.ui.components.GifImage
import com.sisuryax.ui.components.LiquidGlassCard

/**
 * Singleton Manager untuk mengontrol pemutaran WebView SoundCloud secara global & background playback.
 */
object SoundCloudManager {
    private var webViewInstance: WebView? = null
    var appContext: Context? = null

    fun registerWebView(webView: WebView, context: Context) {
        webViewInstance = webView
        appContext = context.applicationContext
    }

    fun getWebView(): WebView? = webViewInstance

    fun togglePlayPause() {
        webViewInstance?.post {
            val js = """
            (function(){
              var playBtn = document.querySelector('.playControl, button[title*="Play"], button[title*="Pause"], .playControls__play');
              if (playBtn) { playBtn.click(); return; }
              var anyBtn = document.querySelector('button[aria-label*="Play"], button[aria-label*="Pause"]');
              if (anyBtn) anyBtn.click();
            })();
            """.trimIndent()
            webViewInstance?.evaluateJavascript(js, null)
        }
    }

    fun skipNext() {
        webViewInstance?.post {
            val js = """
            (function(){
              var nextBtn = document.querySelector('.skipControl__next, button[title*="Next"], button[aria-label*="Next"]');
              if (nextBtn) nextBtn.click();
            })();
            """.trimIndent()
            webViewInstance?.evaluateJavascript(js, null)
        }
    }

    fun skipPrev() {
        webViewInstance?.post {
            val js = """
            (function(){
              var prevBtn = document.querySelector('.skipControl__previous, button[title*="Previous"], button[aria-label*="Previous"]');
              if (prevBtn) prevBtn.click();
            })();
            """.trimIndent()
            webViewInstance?.evaluateJavascript(js, null)
        }
    }
}

// Injeksi JS untuk background playback, tracking metadata, serta pembersihan elemen footer promo/legal
private const val SOUNDCLOUD_DISMISS_JS = """
(function(){
  if (window.__scHide) return; window.__scHide = true;
  try {
    var st = document.createElement('style');
    st.id = 'sc-custom-styles';
    st.textContent = 
      '#onetrust-consent-sdk,#onetrust-banner-sdk,.ot-sdk-container,#onetrust-pc-sdk{display:none!important}' +
      'body{background:#111!important}' +
      'header, .header{background:#111!important}' +
      '.tabBar, nav[role="navigation"], .bottomBar, .mobileNav{bottom: 12px !important; padding-bottom: 8px !important; z-index: 99999 !important; background: rgba(18,18,18,0.95) !important; backdrop-filter: blur(10px) !important;}' +
      'footer, .footer, .legal, .copyright, a[href*="play.google.com"], [class*="appDownload"], [class*="appUpsell"], [class*="appPromo"], [class*="footerLinks"]{display:none!important}';
    if (document.head) document.head.appendChild(st);
  } catch(e){}
  
  function hideEl(el){ try { if(el) el.style.setProperty('display','none','important'); } catch(e){} }
  function hideBannerFor(btn,phrases){
    var p=btn; for(var k=0;k<7&&p;k++){p=p.parentElement;if(!p)break;var txt=(p.innerText||'').toLowerCase();for(var j=0;j<phrases.length;j++){if(txt.indexOf(phrases[j])!==-1&&txt.length<900){hideEl(p);return;}}}
  }
  function clickAndHide(targets,phrases){
    var els=document.querySelectorAll('button,[role=button],a');
    for(var i=0;i<els.length;i++){var t=(els[i].innerText||els[i].textContent||'').trim().toLowerCase();for(var j=0;j<targets.length;j++){if(t===targets[j]){hideBannerFor(els[i],phrases);els[i].style.visibility='hidden';els[i].click();return true;}}}
    return false;
  }
  function hideHeaderButtons(){
    var els=document.querySelectorAll('button,a');
    for(var i=0;i<els.length;i++){var t=(els[i].innerText||els[i].textContent||'').trim().toLowerCase();if(t==='sign in'||t==='listen in app'||t==='library'||t==='download'){hideEl(els[i]);}}
  }

  function hideFooterPromo(){
    try {
      // 1. Sembunyikan semua footer tag & copyright
      var footers = document.querySelectorAll('footer, [role="contentinfo"], .footer');
      for (var f = 0; f < footers.length; f++) { hideEl(footers[f]); }

      // 2. Sembunyikan elemen promo app Google Play & menu footer teks (Charts, Company, About us, Legal, dll)
      var allDivs = document.querySelectorAll('div, section, p, ul');
      for (var i = 0; i < allDivs.length; i++) {
        var el = allDivs[i];
        var txt = (el.innerText || '').toLowerCase();
        // Cek jika container memuat teks footer soundcloud experience
        if (txt.indexOf('enjoy the full soundcloud') !== -1 ||
            (txt.indexOf('google play') !== -1 && txt.indexOf('experience in the app') !== -1) ||
            (txt.indexOf('cookie policy') !== -1 && txt.indexOf('copyright') !== -1)) {
          hideEl(el);
        }
      }

      // 3. Hapus badge / link ke Google Play Store
      var playLinks = document.querySelectorAll('a[href*="play.google.com"], img[alt*="Google Play"], img[src*="google-play"]');
      for (var p = 0; p < playLinks.length; p++) {
        var host = playLinks[p].closest ? playLinks[p].closest('div, section') : playLinks[p].parentElement;
        hideEl(host || playLinks[p]);
      }
    } catch(e){}
  }
  
  // Deteksi status lagu yang sedang dimainkan dan kirim ke Android Foreground Notification
  var lastTitle = "";
  function checkPlayingTrack(){
    try {
      var titleEl = document.querySelector('.playbackSoundBadge__titleLink, .miniplayer__title, a[class*="playbackSoundBadge__title"]');
      var artistEl = document.querySelector('.playbackSoundBadge__lightLink, .miniplayer__username, a[class*="playbackSoundBadge__lightLink"]');
      var playBtn = document.querySelector('.playControl, button[title*="Pause"], .playControls__play');
      var isPlaying = false;
      if (playBtn) {
        var cls = (playBtn.className || '').toLowerCase();
        var titleAttr = (playBtn.getAttribute('title') || '').toLowerCase();
        var labelAttr = (playBtn.getAttribute('aria-label') || '').toLowerCase();
        isPlaying = cls.indexOf('playing') !== -1 || titleAttr.indexOf('pause') !== -1 || labelAttr.indexOf('pause') !== -1;
      }
      
      var t = titleEl ? (titleEl.innerText || titleEl.textContent || '').trim() : '';
      var a = artistEl ? (artistEl.innerText || artistEl.textContent || '').trim() : '';
      
      if (t && (t !== lastTitle || isPlaying)) {
        lastTitle = t;
        if (window.AndroidBridge && window.AndroidBridge.onTrackChanged) {
          window.AndroidBridge.onTrackChanged(t, a || 'SoundCloud', isPlaying);
        }
      }
    } catch(e){}
  }

  function scan(){
    try{
      var b=document.getElementById('onetrust-reject-all-handler');
      if(b){hideBannerFor(b,['keep the scene alive','personalized ads']);b.click();}
      clickAndHide(['reject all','reject'],['keep the scene alive','personalized ads']);
      clickAndHide(['no thanks'],['sign in for a more personalized']);
      hideHeaderButtons();
      hideFooterPromo();
      checkPlayingTrack();
    } catch(e){}
  }
  try{ var obs=new MutationObserver(function(){scan();}); if(document.documentElement) obs.observe(document.documentElement,{childList:true,subtree:true}); } catch(e){}
  scan();
  setInterval(scan,800);
})();
"""

class WebAppInterface(
    private val context: Context,
    private val onBackAction: () -> Unit
) {
    @JavascriptInterface
    fun onBackPressed() {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            onBackAction()
        }
    }

    @JavascriptInterface
    fun onTrackChanged(title: String, artist: String, isPlaying: Boolean) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            MusicBackgroundService.updateState(context, title, artist, isPlaying)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MusicScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }

    fun handleBack() {
        val wv = SoundCloudManager.getWebView()
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBack()
        }
    }

    BackHandler {
        handleBack()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        // WebView 100% Fullscreen dengan statusBarsPadding & navigationBarsPadding
        AndroidView(
            factory = { ctx ->
                // Jika sudah ada instance yang sedang memutar musik di background, gunakan kembali
                val existingWv = SoundCloudManager.getWebView()
                if (existingWv != null && existingWv.parent == null) {
                    isLoading = false
                    existingWv
                } else {
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(0xFF121212.toInt())
                        addJavascriptInterface(WebAppInterface(ctx) { handleBack() }, "AndroidBridge")
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            mediaPlaybackRequiresUserGesture = false
                            allowFileAccess = true
                            @Suppress("DEPRECATION")
                            allowUniversalAccessFromFileURLs = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            userAgentString = "Mozilla/5.0 (Linux; Android 11; Pixel 5) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
                        }
                        webViewClient = object : WebViewClient() {
                            override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                view.evaluateJavascript(SOUNDCLOUD_DISMISS_JS, null)
                            }
                            override fun onPageFinished(view: WebView, url: String) {
                                super.onPageFinished(view, url)
                                view.evaluateJavascript(SOUNDCLOUD_DISMISS_JS, null)
                                postDelayed({
                                    view.evaluateJavascript(SOUNDCLOUD_DISMISS_JS, null)
                                    isLoading = false
                                }, 350)
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView, newProgress: Int) {
                                super.onProgressChanged(view, newProgress)
                                if (newProgress >= 20) {
                                    view.evaluateJavascript(SOUNDCLOUD_DISMISS_JS, null)
                                }
                                if (newProgress >= 80) {
                                    isLoading = false
                                }
                            }
                        }
                        loadUrl("https://m.soundcloud.com/discover")
                        SoundCloudManager.registerWebView(this, ctx)
                    }
                }
            },
            update = { wv ->
                SoundCloudManager.registerWebView(wv, context)
            },
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        )

        // Floating Back Button Liquid Glass di pojok kiri atas
        Box(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 14.dp, top = 8.dp)
                .align(Alignment.TopStart)
        ) {
            IconButton(
                onClick = { handleBack() },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color(0x80000000), CircleShape)
                    .border(1.2.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Loading Overlay dengan Animasi GIF R.raw.loading
        AnimatedVisibility(
            visible = isLoading,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            LiquidGlassCard(
                shape = RoundedCornerShape(26.dp),
                borderWidth = 1.2.dp,
                modifier = Modifier.padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(105.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f), CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        GifImage(
                            rawResId = R.raw.loading,
                            modifier = Modifier
                                .size(95.dp)
                                .clip(CircleShape)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    AnimatedTungguText(
                        prefix = "Memuat Musik",
                        color = Color.White
                    )
                }
            }
        }
    }
}
