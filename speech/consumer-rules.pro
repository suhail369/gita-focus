# Google's speech library finds this class by its name and creates it. Its own rule keeps the class but not the
# constructor, which current build tools then remove. Without it, the release build crashes when listening starts.
-keep class com.google.mlkit.common.internal.CommonComponentRegistrar { <init>(); }
