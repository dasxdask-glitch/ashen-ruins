"""Original GLR encounter scores; no third-party song recordings.
Run after installing NumPy, SciPy, FluidSynth, TimGM6mb soundfont and ffmpeg.
"""
import ctypes as C, ctypes.util, numpy as np, math, subprocess, json, sys
from pathlib import Path
from scipy.signal import butter,sosfilt
P=Path(sys.argv[1])/"src/main/resources/assets/glr/sounds/music"; P.mkdir(parents=True,exist_ok=True)
SR=44100
lib=C.CDLL(ctypes.util.find_library("fluidsynth"))
def fn(name,args,ret=C.c_int):
 f=getattr(lib,name);f.argtypes=args;f.restype=ret;return f
ptr=C.c_void_p; I=C.c_int; D=C.c_double; S=C.c_char_p
newsettings=fn('new_fluid_settings',[],ptr);setnum=fn('fluid_settings_setnum',[ptr,S,D]);setint=fn('fluid_settings_setint',[ptr,S,I]);newsynth=fn('new_fluid_synth',[ptr],ptr);load=fn('fluid_synth_sfload',[ptr,S,I]);select=fn('fluid_synth_program_select',[ptr,I,I,I,I]);on=fn('fluid_synth_noteon',[ptr,I,I,I]);off=fn('fluid_synth_noteoff',[ptr,I,I]);cc=fn('fluid_synth_cc',[ptr,I,I,I]);write=fn('fluid_synth_write_float',[ptr,I,ptr,I,I,ptr,I,I]);delsynth=fn('delete_fluid_synth',[ptr],None);delsettings=fn('delete_fluid_settings',[ptr],None)
tracks=[('iron_general_theme','Iron Dominion',64.0,32,38),('sovereign_theme','Crown of Cinders',54.084512,24,40),('imperial_trial','Legions of the Furnace',61.935488,32,36)]
inst={0:(48,40,89),1:(42,58,98),2:(60,53,102),3:(57,77,91),4:(52,65,68),5:(47,48,100),6:(55,64,76),7:(49,90,78),8:(14,35,55),10:(46,36,67)}
prog=[[(0,3,7),(-2,1,5),(-4,0,3),(-5,-1,2),(0,3,7),(1,5,8),(-4,0,3),(-5,-1,2)],[(0,3,7),(1,5,8),(0,3,7),(-4,0,3),(-2,1,5),(1,5,8),(-5,-1,2),(-5,-1,2)],[(0,3,7),(0,3,6),(1,5,8),(0,3,7),(-3,0,4),(1,5,8),(-5,-1,2),(-5,-1,2)]]
motifs=[[(0,0,1.4),(1.5,7,.45),(2,5,.9),(3,3,.9)],[(0,0,1.75),(2,1,.85),(3,7,.85)],[(0,0,.65),(.75,3,.65),(1.5,1,.4),(2,0,.85),(3,7,.75)]]
def make(idx,path,duration,bars,root):
 rng=np.random.default_rng(9001+idx);beat=duration/(bars*4);events=[]; drums=[]
 def note(ch,b,n,length,vel):
  if b*beat>=duration-.08:return
  t=int(b*beat*SR);end=min(int((b+length)*beat*SR),int((duration-.04)*SR))
  if end>t:events.extend([(t,1,ch,int(n),int(np.clip(vel,1,127))),(end,0,ch,int(n),0)])
 def hit(b,kind,amp):drums.append((b*beat,kind,amp))
 for bar in range(bars):
  base=bar*4; chord=prog[idx][bar%8];section=bar//8; final=bar>=bars-8; lift=(section>0); energy=1 if bar<4 else 2 if not final else 3
  if idx==0:pulse=[0,.75,1.5,2,2.75,3.5] if lift else [0,1,2,3]
  elif idx==1:pulse=[0,.5,1.5,2,2.5,3.5] if lift else [0,1.5,2.5]
  else:pulse=[0,.5,1,1.5,2,2.5,3,3.5]
  for k,o in enumerate(pulse):
   pitch=root+12+chord[(k//2)%3] if idx!=1 else root+12+chord[(k+bar)%3]
   note(0,base+o,pitch,.32 if idx==2 else .46,68+energy*8+(k%2==0)*10)
   if lift:note(7,base+o,pitch+12,.28,47+energy*7)
  for o in (0,2):
   note(1,base+o,root+chord[0],1.65,79+energy*6)
   note(5,base+o,root-12+chord[0],.85,85+energy*8)
  for n in chord:
   note(4,base,root+24+n,3.85,48+energy*8)
   if idx==1 or final:note(7,base,root+36+n,3.8,43+energy*6)
  if bar>=2:
   for k,(o,interval,l) in enumerate(motifs[idx]):
    n=root+24+chord[0]+interval
    if bar%4==3:n=root+24+chord[0]+[7,5,3,1][k%4]
    if idx==1 and bar%4==2:n-=12
    if final and idx!=2:n+=12
    note(2,base+o,n,l,79+energy*6)
    if final or (idx==0 and bar%2==0):note(3,base+o,n-12,l*.92,65+energy*6)
  if bar%4==0 or final:
   note(3,base,root+12+chord[0],1.3,96)
   note(6,base,root+12+chord[2],.55,83)
   hit(base,'impact',.47)
  if idx==1 and bar%2==0:note(8,base+3,root+36+chord[0],.7,66)
  if idx==1 and lift:
   for k in range(8):note(10,base+k/2,root+24+chord[k%3],.38,57+energy*4)
  for o in ([0,2,3.5] if idx==0 else [0,2.5] if idx==1 else [0,1.5,2,3.25]):hit(base+o,'taiko',.43 if o==0 else .30)
  for o in ([1,3] if idx!=2 else [.5,1,2.5,3]):hit(base+o,'snare',.24+energy*.025)
  if idx==2 or final:
   for k in range(8):hit(base+k*.5,'hat',.08 if k%2 else .14)
  if bar%8==7:
   for k in range(4):hit(base+3+k*.25,'snare',.20+.04*k)
   hit(base+3.75,'impact',.25)
 sett=newsettings();setnum(sett,b'synth.sample-rate',SR);setnum(sett,b'synth.gain',.48);setint(sett,b'synth.polyphony',128)
 synth=newsynth(sett);sf=load(synth,b'/usr/share/sounds/sf2/TimGM6mb.sf2',1);assert sf>=0
 for ch,(program,pan,vol) in inst.items():select(synth,ch,sf,0,program);cc(synth,ch,10,pan);cc(synth,ch,7,vol);cc(synth,ch,91,36 if idx==1 else 24)
 N=round(duration*SR);audio=np.zeros((N,2),dtype=np.float32);last=0
 def render(end):
  nonlocal last
  while end>last:
   length=min(end-last,16384);buf=audio[last:last+length];p=buf.ctypes.data;write(synth,length,p,0,2,p,1,2);last+=length
 for t,act,ch,n,v in sorted(events):
  render(t);on(synth,ch,n,v) if act else off(synth,ch,n)
 render(N);delsynth(synth);delsettings(sett)
 for time,kind,amp in drums:
  ln={'taiko':.48,'snare':.22,'hat':.11,'impact':.85}[kind];t=np.arange(round(SR*ln))/SR;noise=rng.normal(0,1,len(t))
  if kind=='taiko':
   phase=2*np.pi*(48*t+51*(1-np.exp(-t*23))/23);w=(np.sin(phase)*.72+np.sin(phase*1.52)*.18)*np.exp(-t*11)+noise*.10*np.exp(-t*45)
  elif kind=='impact':w=(np.sin(2*np.pi*(33*t+19*(1-np.exp(-t*10))/10))*.75+noise*.09)*np.exp(-t*5)
  elif kind=='snare':w=sosfilt(butter(2,[900,8500],btype='bandpass',fs=SR,output='sos'),noise)*np.exp(-t*21)*.6+np.sin(2*np.pi*178*t)*np.exp(-t*26)*.23
  else:w=sosfilt(butter(2,5500,btype='highpass',fs=SR,output='sos'),noise)*np.exp(-t*38)*.7
  w*=amp*np.minimum(t/.002,1);pos=int(time*SR);L=min(len(w),N-pos)
  if L<=0:continue
  pan=.5+rng.uniform(-.13,.13);audio[pos:pos+L,0]+=w[:L]*math.sqrt(1-pan);audio[pos:pos+L,1]+=w[:L]*math.sqrt(pan)
 dry=audio.copy()
 for delay,g in [(0.081,.11),(.143,.065),(.227,.045)]:
  k=int(delay*SR);audio[k:]+=dry[:-k,::-1]*g
 audio=np.tanh(audio*1.12);audio*=.91/max(.01,np.max(np.abs(audio)));fade=int(.025*SR);audio[:fade]*=np.linspace(0,1,fade)[:,None];audio[-fade:]*=np.linspace(1,0,fade)[:,None]
 out=P/(path+'.ogg');subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(SR),'-ac','2','-i','-','-c:a','libvorbis','-q:a','5',str(out)],input=audio.astype('<f4').tobytes(),check=True)
 actual=float(subprocess.check_output(['ffprobe','-v','error','-show_entries','format=duration','-of','default=noprint_wrappers=1:nokey=1',str(out)],text=True))
 assert abs(actual-duration)<.1,(path,actual,duration)
 assert out.stat().st_size>10000
 print(path, 'duration',actual,'rms',round(float(np.sqrt(np.mean(audio**2))),3),out.stat().st_size,flush=True)
for i,(path,title,sec,bars,root) in enumerate(tracks):make(i,path,sec,bars,root)
# Verify the existing streamed sound registrations point to these exact files.
sounds=json.loads((P.parent.parent/"sounds.json").read_text())
for path,title,sec,bars,root in tracks:
 assert any(isinstance(x,dict) and x.get("name")=="glr:music/"+path and x.get("stream") for x in sounds[path]["sounds"]),path
print("All three original streamed boss tracks generated and verified.")
