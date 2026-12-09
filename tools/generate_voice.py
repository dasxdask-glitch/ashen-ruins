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
empress=KPipeline(lang_code="a",device="cpu",repo_id="hexgrad/Kokoro-82M")
court=KPipeline(lang_code="b",device="cpu",repo_id="hexgrad/Kokoro-82M")
with tempfile.TemporaryDirectory() as tmp:
    for key,text in lines.items():
        wav=Path(tmp)/"line.wav"
        cheer=key.startswith("cheer")
        voice="bm_george" if cheer else "af_bella"
        pipeline=court if cheer else empress
        print(f"Generating {key}: {voice}",flush=True)
        chunks=[audio.cpu().numpy() if hasattr(audio,"cpu") else np.asarray(audio) for _,_,audio in pipeline(text,voice=voice,speed=1.0)]
        if not chunks: raise RuntimeError("Empty voice audio: "+key)
        sf.write(wav,np.concatenate(chunks),24000)
        subprocess.run(["ffmpeg","-v","error","-y","-i",str(wav),"-af","loudnorm=I=-14:TP=-1.5:LRA=9","-ac","1","-c:a","libvorbis","-q:a","5",str(out/(key+".ogg"))],check=True)
print("Voice generator: Kokoro neural TTS (af_bella / bm_george)")
