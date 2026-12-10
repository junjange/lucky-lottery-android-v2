"""'내 번호' 탭 아이콘: 앱 아이콘(icon.svg)과 같은 하트 잎 네 장을 한 색 실루엣으로.

탭 아이콘은 한 색으로 칠해지므로(선택=브랜드 초록, 비선택=회색) 두 톤 대신 잎 사이 틈을
앱 아이콘(14)보다 넓게(22) 둬서 24pt에서도 네 장이 갈라져 보이게 한다.
회전·이동을 좌표에 미리 적용해 transform 없는 path 하나로 만든다(Xcode SVG 호환).

    python3 tab.py   # 레포 루트 기준 경로에 두 파일을 쓴다
"""
import math, os, re

LEAF = "M 0 0 C -48 -28, -70 -64, -60 -94 C -50 -124, -14 -126, 0 -98 C 14 -126, 50 -124, 60 -94 C 70 -64, 48 -28, 0 0 Z"
GAP = 22
RADIUS = 10.5   # 24 그리드에서 중심부터 잎 끝까지 거리
FARTHEST = 136.4 + (GAP - 14)  # 잎 끝이 중심에서 떨어진 거리(icon.svg 단위)
ROOT = os.path.join(os.path.dirname(__file__), "..", "..")

def path_24():
    s = RADIUS / FARTHEST
    nums = [float(n) for n in re.findall(r"-?\d+(?:\.\d+)?", LEAF)]
    pts = list(zip(nums[0::2], nums[1::2]))  # M p0, C p1 p2 p3, C ...
    out = []
    for angle in (-45, 45, 135, 225):
        a = math.radians(angle)
        def tf(x, y):
            y -= GAP
            rx, ry = x * math.cos(a) - y * math.sin(a), x * math.sin(a) + y * math.cos(a)
            return f"{12 + rx * s:.3f},{12 + ry * s:.3f}"
        d = "M" + tf(*pts[0])
        for i in range(1, len(pts), 3):
            d += "C" + " ".join(tf(*p) for p in pts[i:i + 3])
        out.append(d + "Z")
    return "".join(out)

d = path_24()
open(os.path.join(ROOT, "core/ui/src/commonMain/composeResources/drawable/ic_clover.xml"), "w").write(
    '<!-- \'내 번호\' 탭 아이콘. docs/app-icon/tab.py가 만든다 -->\n'
    '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
    '    android:width="24dp"\n    android:height="24dp"\n'
    '    android:viewportWidth="24"\n    android:viewportHeight="24">\n'
    f'    <path\n        android:fillColor="#FF30AA5B"\n        android:pathData="{d}" />\n</vector>\n')
open(os.path.join(ROOT, "iosApp/iosApp/Assets.xcassets/ic_clover.imageset/ic_clover.svg"), "w").write(
    '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24">\n'
    f'  <path d="{d}" fill="#000000"/>\n</svg>\n')
