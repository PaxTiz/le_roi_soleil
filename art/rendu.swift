// Photographie une page web, fond transparent : swift rendu.swift page.html image.png largeur hauteur [largeur de l'image, en pixels, quel que soit l'ecran]
import WebKit
let a = CommandLine.arguments, w = Double(a[3])!, h = Double(a[4])!
let app = NSApplication.shared; app.setActivationPolicy(.accessory)
final class D: NSObject, WKNavigationDelegate {
  func webView(_ v: WKWebView, didFinish n: WKNavigation!) {
    DispatchQueue.main.asyncAfter(deadline: .now() + 1.5) {
      let c = WKSnapshotConfiguration(); c.snapshotWidth = NSNumber(value: a.count > 5 ? Double(a[5])! / win.backingScaleFactor : w); v.takeSnapshot(with: c) { img, err in
        guard let t = img?.tiffRepresentation, let r = NSBitmapImageRep(data: t) else { print("echec", err as Any); exit(1) }
        try! r.representation(using: .png, properties: [:])!.write(to: URL(fileURLWithPath: a[2])); print(r.pixelsWide, r.pixelsHigh); exit(0)
      }
    }
  }
}
let d = D(), v = WKWebView(frame: NSRect(x: 0, y: 0, width: w, height: h)); v.navigationDelegate = d; v.setValue(false, forKey: "drawsBackground")
let win = NSWindow(contentRect: v.frame, styleMask: .borderless, backing: .buffered, defer: false); win.contentView = v
v.loadFileURL(URL(fileURLWithPath: a[1]), allowingReadAccessTo: URL(fileURLWithPath: "/"))
DispatchQueue.main.asyncAfter(deadline: .now() + 40) { print("trop long"); exit(2) }
app.run()
