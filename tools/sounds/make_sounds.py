# Synthesises the app's three interface sounds into app/src/main/res/raw, from sine partials only:
# nothing sampled, so they are the project's own work under its licence.
#   python3 tools/sounds/make_sounds.py app/src/main/res/raw     (needs numpy and ffmpeg with libvorbis)
# sent: a short note rising from 620 to 930 Hz over a breath of filtered noise, 0.16 s.
# received: two soft bell notes a fifth apart (G5 then D6), 0.36 s.
# wrong: two low rounded knocks going down (E4 then C4), 0.26 s.
import subprocess, sys, tempfile, wave
import numpy as np

SR = 48000


def env(n, attack, decay):
    t = np.arange(n) / SR
    return np.clip(t / attack, 0, 1) * np.exp(-t / decay)


def tone(freq, dur, attack, decay, partials, glide=None):
    n = int(SR * dur)
    t = np.arange(n) / SR
    f = freq if glide is None else freq * (glide / freq) ** (t / dur)
    phase = 2 * np.pi * np.cumsum(np.broadcast_to(f, t.shape)) / SR
    return sum(a * np.sin(k * phase) for k, a in partials) * env(n, attack, decay)


def place(total, parts):
    out = np.zeros(int(SR * total))
    for start, sig in parts:
        i = int(SR * start)
        out[i:i + len(sig)] += sig[:len(out) - i]
    return out


def finish(sig, peak):
    fade = int(SR * 0.01)
    sig[-fade:] *= np.linspace(1, 0, fade)
    return sig / np.max(np.abs(sig)) * peak


def sounds():
    noise = np.random.default_rng(7).standard_normal(int(SR * 0.12))
    air = np.convolve(noise, np.ones(24) / 24, 'same') * env(len(noise), 0.02, 0.03) * 0.25
    sent = place(0.16, [(0, tone(620, 0.15, 0.003, 0.045, ((1, 1), (2, 0.18)), glide=930)), (0, air)])
    bell = ((1, 1.0), (2, 0.12), (3, 0.05))
    received = place(0.36, [(0, tone(784, 0.3, 0.004, 0.08, bell)), (0.075, tone(1175, 0.28, 0.004, 0.09, bell) * 0.8)])
    knock = ((1, 1.0), (2, 0.25), (3, 0.1))
    wrong = place(0.26, [(0, tone(330, 0.1, 0.003, 0.035, knock)), (0.11, tone(262, 0.14, 0.003, 0.045, knock))])
    return {'sent': finish(sent, 0.5), 'received': finish(received, 0.45), 'wrong': finish(wrong, 0.5)}


def main(out_dir):
    for name, sig in sounds().items():
        with tempfile.NamedTemporaryFile(suffix='.wav') as tmp:
            with wave.open(tmp.name, 'wb') as w:
                w.setnchannels(1)
                w.setsampwidth(2)
                w.setframerate(SR)
                w.writeframes((sig * 32767).astype('<i2').tobytes())
            subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', tmp.name, '-c:a', 'libvorbis', '-q:a', '5',
                            '-map_metadata', '-1', f'{out_dir}/sound_{name}.ogg'], check=True)


if __name__ == '__main__':
    main(sys.argv[1])
