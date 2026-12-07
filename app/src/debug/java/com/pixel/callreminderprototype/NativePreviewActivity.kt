package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.platform.host.NativeComposeHostActivity

/**
 * Debug-only launcher for exercising the reusable native Compose host.
 *
 * This Activity exists only in the debug manifest. The release launcher
 * remains MainActivity until a separately approved production cutover.
 */
class NativePreviewActivity : NativeComposeHostActivity()
