#pragma once
#import <UIKit/UIKit.h>
#include "jni.h"

#define CLIPBOARD_COPY 2000
#define CLIPBOARD_PASTE 2001

UIViewController* tmpRootVC;

void showDialog(NSString* title, NSString* message);
void showErrorDialog(NSError *error);
// Presents a confirmation action sheet anchored to sourceView
void showConfirmActionSheet(UIViewController *presenter, UIView *sourceView, NSString *title, NSString *message, BOOL destructive, void(^confirmHandler)(void));
// Presents a "save as" alert with a name text field. discardHandler, when given,
// adds a destructive action discarding the unsaved changes.
void showSaveFileDialog(UIViewController *presenter, NSString *currentFileName, NSString *message, void(^saveHandler)(NSString *name), void(^discardHandler)(void));
// Writes json to path, showing a dialog if serializing or writing fails
BOOL writeJSONToFileWithErrorDialog(id json, NSString *path);
jstring UIKit_accessClipboard(JNIEnv* env, jint action, jstring copySrc);
void UIKit_launchMinecraftSurfaceVC(UIWindow *window, NSDictionary *metadata);
void UIKit_returnToSplitView();
void launchInitialViewController(UIWindow *window);

void AWTInputBridge_sendKey(int keycode);
