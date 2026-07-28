# Project-specific rules can be added here as features are implemented.
############################################
# Hilt / Dagger
############################################

-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class hilt_aggregated_deps.** { *; }

############################################
# Application
############################################

-keep class com.timemate.ai.TimeMateApplication { *; }

############################################
# Broadcast Receivers
############################################

-keep class com.timemate.ai.notification.ReminderReceiver { *; }
-keep class com.timemate.ai.notification.BootReceiver { *; }

############################################
# Room
############################################

-keep class androidx.room.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }

############################################
# Keep annotation information
############################################

-keepattributes *Annotation*