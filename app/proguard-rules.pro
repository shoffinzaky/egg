# Saves store enum constants by name (Species.KUCING -> "KUCING"); keep them stable.
-keepclassmembers enum com.telurku.app.** { *; }
-keepnames class com.telurku.app.game.** { *; }
