package br.com.nexus.chatfloat;

/** Pure window bounds logic, independent of Android for CI tests. */
final class Geometry {
    final int x, y, width, height;
    private Geometry(int x, int y, int width, int height) {
        this.x=x; this.y=y; this.width=width; this.height=height;
    }
    static Geometry fit(int x, int y, int w, int h, int sw, int sh, int minW, int minH) {
        sw=Math.max(1,sw); sh=Math.max(1,sh);
        w=clamp(w,Math.min(minW,sw),sw); h=clamp(h,Math.min(minH,sh),sh);
        return new Geometry(clamp(x,0,sw-w),clamp(y,0,sh-h),w,h);
    }
    static int clamp(int n,int lo,int hi) { return Math.max(lo,Math.min(hi,n)); }
}
