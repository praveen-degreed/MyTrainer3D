plugins { id("fitness.feature") }

// The licence texts have to ship with the app.
android { sourceSets["main"].assets.srcDir("../../third_party/assets") }
