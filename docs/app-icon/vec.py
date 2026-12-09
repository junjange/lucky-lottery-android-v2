import sys
FAT="M 0 0 C -48 -28, -70 -64, -60 -94 C -50 -124, -14 -126, 0 -98 C 14 -126, 50 -124, 60 -94 C 70 -64, 48 -28, 0 0 Z"
STEM="M 8 14 C 26 54, 36 84, 68 106"
def vec(size,viewport,cx,cy,s,dark,light,stem,comment):
    x=[f'<?xml version="1.0" encoding="utf-8"?>',f'<!-- {comment} -->',
       f'<vector xmlns:android="http://schemas.android.com/apk/res/android"',
       f'    android:width="{size}dp"',f'    android:height="{size}dp"',
       f'    android:viewportWidth="{viewport}"',f'    android:viewportHeight="{viewport}">',
       f'    <group android:translateX="{cx}" android:translateY="{cy}" android:scaleX="{s}" android:scaleY="{s}">',
       ]
    for i,a in enumerate([-45,45,135,225]):
        c=dark if i%2==0 else light
        x+= [f'        <group android:rotation="{a}">',
             f'            <group android:translateY="-14">',
             f'                <path android:pathData="{FAT}" android:fillColor="{c}" />',
             f'            </group>','        </group>']
    x+=['    </group>','</vector>','']
    return '\n'.join(x)
GD='#FF23904A'; GL='#FF3DBE6A'
s108=round(32.5/136.4,4)  # farthest point is 136.4 from center -> within 33dp safe radius
open('ic_launcher_foreground.xml','w').write(vec(108,108,54,54,s108,GD,GL,GD,'앱 아이콘 전경: 두 톤 네잎클로버. 적응형 아이콘 안전 영역(지름 66dp) 안에 들어가게 둔다.'))
open('ic_launcher_monochrome.xml','w').write(vec(108,108,54,54,s108,'#FF000000','#FF000000','#FF000000','Android 13+ 테마 아이콘: 전경과 같은 모양을 한 색으로. 시스템이 색을 입힌다'))
open('ic_notification.xml','w').write(vec(24,24,12,12,round(11/136.4,4),'#FFFFFFFF','#FFFFFFFF','#FFFFFFFF','알림 작은 아이콘: 흰 실루엣. 상태 바는 이 모양을 한 색으로만 그린다'))
print(s108)
