yt-dlp's EJS solver (https://github.com/yt-dlp/ejs), release 0.8.0 plus its unreleased fix 40b7a7d (players since 20780: keep the prototype helper calls; ported into the core by hand), Unlicense (meriyah: ISC, astring: MIT, bundled).
It reads YouTube's player script and answers its `n` and signature challenges; the Android app runs it in a
hidden WebView (Cipher.kt / WebSolver.kt) for the videos only the TV client serves (made for kids, some labels).

    yt.solver.lib.min.js   sha256 c55987fe697e5b9ee18830163f7af85327e9bb5c3e674b969d38c8d205eaa577
    yt.solver.core.min.js  sha256 410233228355d67f006b5a508e7808aa4fa2aecc0dcfe3032db4bfd9ff0c6b3a
