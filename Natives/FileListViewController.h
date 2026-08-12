#import <UIKit/UIKit.h>

@interface FileListViewController : UITableViewController

@property NSString* listPath;
@property (nonatomic, copy) void (^whenDelete)(NSString* name);
@property(nonatomic, copy) void (^whenItemSelected)(NSString* name);

// Presents a file picker for listPath as a popover anchored to sourceView/sourceRect
+ (void)presentFromViewController:(UIViewController *)presenter
    listPath:(NSString *)listPath
    sourceView:(UIView *)sourceView
    sourceRect:(CGRect)sourceRect
    delegate:(id<UIPopoverPresentationControllerDelegate>)delegate
    itemSelected:(void (^)(NSString *name))itemSelected;

@end
