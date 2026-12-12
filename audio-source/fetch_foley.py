from pathlib import Path
import urllib.request,re,json,concurrent.futures
root=Path(__file__).resolve().parent
items=[('swish-outdoor','https://freesound.org/people/fattirewhitey/sounds/381410/'),('rim','https://freesound.org/people/reedhos/sounds/244348/'),('bounce','https://freesound.org/people/zmobie/sounds/319765/'),('board','https://freesound.org/people/PerMagnusLindborg/sounds/324247/')]
def fetch(item):
 name,url=item
 req=urllib.request.Request(url,headers={'User-Agent':'Mozilla/5.0'})
 s=urllib.request.urlopen(req,timeout=25).read().decode()
 assert 'creativecommons.org/publicdomain/zero/1.0' in s or 'Creative Commons 0' in s,('License missing',name)
 links=re.findall(r'https://cdn\.freesound\.org/previews/[^\s\"<>]+-hq\.mp3',s)
 assert links,(name,'public preview missing')
 link=links[0];data=urllib.request.urlopen(link,timeout=25).read();(root/(name+'-original.mp3')).write_bytes(data)
 return {'name':name,'source':url,'preview':link,'license':'CC0 1.0','bytes':len(data)}
with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:results=list(pool.map(fetch,items))
(root/'foley-sources.json').write_text(json.dumps(results,indent=2));print(json.dumps(results,indent=2))
