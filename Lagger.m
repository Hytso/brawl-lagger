#import <UIKit/UIKit.h>

static UIWindow *gWin = nil;

__attribute__((constructor)) static void bl_init(void) {
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, (int64_t)(3 * NSEC_PER_SEC)),
                   dispatch_get_main_queue(), ^{
        UIWindowScene *sc = nil;
        for (UIScene *s in UIApplication.sharedApplication.connectedScenes)
            if ([s isKindOfClass:UIWindowScene.class]) { sc = (UIWindowScene *)s; break; }
        if (!sc) return;
        gWin = [[UIWindow alloc] initWithWindowScene:sc];
        gWin.windowLevel = UIWindowLevelAlert + 100;
        gWin.backgroundColor = UIColor.clearColor;
        UIViewController *vc = [UIViewController new];
        vc.view.backgroundColor = UIColor.clearColor;
        UIView *box = [[UIView alloc] initWithFrame:CGRectMake(40, 120, 80, 80)];
        box.backgroundColor = UIColor.redColor;
        [vc.view addSubview:box];
        gWin.rootViewController = vc;
        gWin.hidden = NO;
    });
}
