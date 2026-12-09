import sys
FAT="M 0 0 C -48 -28, -70 -64, -60 -94 C -50 -124, -14 -126, 0 -98 C 14 -126, 50 -124, 60 -94 C 70 -64, 48 -28, 0 0 Z"
STEM="M 8 14 C 26 54, 36 84, 68 106"
GD='#23904A'; GL='#3DBE6A'
def clover(cx,cy,s,dark=GD,light=GL,stem=GD,gap=14):
    g=f'<g transform="translate({cx} {cy}) scale({s})">'
    for i,a in enumerate([-45,45,135,225]):
        g+=f'<g transform="rotate({a}) translate(0 {-gap})"><path d="{FAT}" fill="{dark if i%2==0 else light}"/></g>'
    return g+'</g>'
def svg(body,bg=None,vb="0 0 1024 1024",w=1024,h=1024):
    r=f'<rect x="-5000" y="-5000" width="20000" height="20000" fill="{bg}"/>' if bg else ''
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vb}" width="{w}" height="{h}">{r}{body}</svg>'
mode=sys.argv[1]
if mode=='icon': print(svg(clover(512,512,2.3),'#FFFFFF'))
if mode=='raw': print(svg(clover(512,512,1.0)))
if mode=='logo':  # transparent, clover fills the box (splash / launch)
    print(svg(clover(512,512,3.6),None))
if mode=='legacy':  # API 24-25 launchers: rounded square, white, transparent corners
    print(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024" width="1024" height="1024"><defs><clipPath id="c"><rect x="64" y="64" width="896" height="896" rx="180"/></clipPath></defs><g clip-path="url(#c)"><rect width="1024" height="1024" fill="#FFFFFF"/>{clover(512,512,2.0)}</g></svg>')
if mode=='legacyround':
    print(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024" width="1024" height="1024"><defs><clipPath id="c"><circle cx="512" cy="512" r="448"/></clipPath></defs><g clip-path="url(#c)"><rect width="1024" height="1024" fill="#FFFFFF"/>{clover(512,512,2.0)}</g></svg>')
if mode=='launch':
    # 1179x2556 @3x, white; logo box 360px centered (same as the old LaunchLogo)
    print(f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1179 2556" width="1179" height="2556"><rect width="1179" height="2556" fill="#FFFFFF"/>{clover(589.5,1278,360/1024*3.6)}</svg>')
