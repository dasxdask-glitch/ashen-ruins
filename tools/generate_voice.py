"""Generate original dialogue using neural TTS only."""
from pathlib import Path
import json,tempfile,subprocess
from kokoro import KPipeline
import numpy as np
import soundfile as sf
root=Path(__file__).resolve().parents[1]
out=root/"src/main/resources/assets/ashenruins/sounds/voice"
out.mkdir(parents=True,exist_ok=True)
lines=json.loads((root/"tools/voice_lines.json").read_text())
pipeline=KPipeline(lang_code="b",device="cpu",repo_id="hexgrad/Kokoro-82M")
with tempfile.TemporaryDirectory() as tmp:
    for key,text in lines.items():
        wav=Path(tmp)/"line.wav"
        voice="bm_george" if key.startswith("cheer") else "bf_emma"
        chunks=[audio.cpu().numpy() if hasattr(audio,"cpu") else np.asarray(audio) for _,_,audio in pipeline(text,voice=voice,speed=1.0 if key.startswith("cheer") else .96)]
        if not chunks: raise RuntimeError("Empty voice audio: "+key)
        sf.write(wav,np.concatenate(chunks),24000)
        subprocess.run(["ffmpeg","-v","error","-y","-i",str(wav),"-af","highpass=f=75,loudnorm=I=-16:TP=-1.5:LRA=8","-ac","1","-c:a","libvorbis","-q:a","5",str(out/(key+".ogg"))],check=True)
print("Voice generator: Kokoro neural TTS (bf_emma / bm_george)")
