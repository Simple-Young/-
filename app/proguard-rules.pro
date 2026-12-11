# sshj / bouncycastle / eddsa use reflection heavily
-keep class net.schmizz.** { *; }
-keep class com.hierynomus.** { *; }
-keep class org.bouncycastle.** { *; }
-keep class net.i2p.crypto.eddsa.** { *; }
-dontwarn org.bouncycastle.**
-dontwarn net.i2p.crypto.eddsa.**
-dontwarn com.hierynomus.**
-dontwarn net.schmizz.**

# Moquette / netty
-keep class io.moquette.** { *; }
-keep class io.netty.** { *; }
-dontwarn io.netty.**
-dontwarn io.moquette.**
-dontwarn org.reactives.**

# Paho
-keep class org.eclipse.paho.** { *; }
-dontwarn org.eclipse.paho.**

# NanoHTTPD
-keep class fi.iki.elonen.** { *; }
-dontwarn fi.iki.elonen.**

# commons-net
-keep class org.apache.commons.net.** { *; }
-dontwarn org.apache.commons.net.**

# slf4j
-dontwarn org.slf4j.**
