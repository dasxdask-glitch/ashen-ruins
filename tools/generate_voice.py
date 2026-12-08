"""Original scripted dialogue. Prefer Kokoro bf_emma; use eSpeak NG if unavailable."""
from pathlib import Path
import json, tempfile, subprocess, sys
root=Path(__file__).resolve().parents[1]
out=root/"src/main/resources/assets/ashenruins/sounds/voice"
out.mkdir(parents=True,exist_ok=True)
lines=json.loads((root/"tools/voice_lines.json").read_text())
pipeline=None
if "--kokoro" in sys.argv:
    from kokoro import KPipeline
    import numpy as np
    import soundfile as sf
    pipeline=KPipeline(lang_code="b",device="cpu")
with tempfile.TemporaryDirectory() as tmp:
    for key,text in lines.items():
        wav=Path(tmp)/"line.wav"
        if pipeline:
            chunks=[audio.cpu().numpy() if hasattr(audio,"cpu") else np.asarray(audio) for _,_,audio in pipeline(text,voice="bf_emma",speed=.91)]
            if not chunks: raise RuntimeError("Empty voice audio")
            sf.write(wav,np.concatenate(chunks),24000)
        else:
            subprocess.run(["espeak-ng","-v","en-gb+f3","-s","142","-p","39","-w",str(wav),text],check=True)
        subprocess.run(["ffmpeg","-v","error","-y","-i",str(wav),"-af","highpass=f=100,aecho=0.8:0.88:55|110:0.14|0.08","-ac","1","-c:a","libvorbis","-q:a","4",str(out/(key+".ogg"))],check=True)
print("Voice generator:", "Kokoro bf_emma" if pipeline else "eSpeak NG fallback")
