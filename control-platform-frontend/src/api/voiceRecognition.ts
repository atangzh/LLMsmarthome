import axios from 'axios'

// 调用后端代理进行语音识别
export async function recognizeSpeech(audioData: string, len: number): Promise<string> {
  try {
    const response = await axios.post('/api/voice/recognize', {
      speech: audioData,
      format: 'pcm',
      rate: 16000,
      channel: 1,
      len: len
    })

    if (response.data.success) {
      return response.data.result
    } else {
      throw new Error(response.data.error || '语音识别失败')
    }
  } catch (error: any) {
    console.error('语音识别失败:', error)
    throw new Error(error.response?.data?.error || error.message || '语音识别失败')
  }
}

// 将 Float32Array 转换为 16-bit PCM
function floatTo16BitPCM(input: Float32Array): ArrayBuffer {
  const buffer = new ArrayBuffer(input.length * 2)
  const view = new DataView(buffer)
  for (let i = 0; i < input.length; i++) {
    const s = Math.max(-1, Math.min(1, input[i]))
    view.setInt16(i * 2, s < 0 ? s * 0x8000 : s * 0x7FFF, true)
  }
  return buffer
}

// 将 ArrayBuffer 转换为 Base64
function arrayBufferToBase64(buffer: ArrayBuffer): string {
  const bytes = new Uint8Array(buffer)
  let binary = ''
  for (let i = 0; i < bytes.byteLength; i++) {
    binary += String.fromCharCode(bytes[i])
  }
  return btoa(binary)
}

// 录制音频 (PCM 格式)
export function recordAudio(): Promise<{ audioData: string; len: number }> {
  return new Promise((resolve, reject) => {
    navigator.mediaDevices.getUserMedia({ audio: true })
      .then(stream => {
        const audioContext = new AudioContext({ sampleRate: 16000 })
        const source = audioContext.createMediaStreamSource(stream)
        const processor = audioContext.createScriptProcessor(4096, 1, 1)

        const audioChunks: Float32Array[] = []

        processor.onaudioprocess = (event) => {
          const channelData = event.inputBuffer.getChannelData(0)
          audioChunks.push(new Float32Array(channelData))
        }

        source.connect(processor)
        processor.connect(audioContext.destination)

        // 3秒后停止录音
        setTimeout(() => {
          processor.disconnect()
          source.disconnect()
          stream.getTracks().forEach(track => track.stop())
          audioContext.close()

          // 合并音频数据
          const totalLength = audioChunks.reduce((acc, chunk) => acc + chunk.length, 0)
          const mergedAudio = new Float32Array(totalLength)
          let offset = 0
          for (const chunk of audioChunks) {
            mergedAudio.set(chunk, offset)
            offset += chunk.length
          }

          // 转换为 16-bit PCM
          const pcmBuffer = floatTo16BitPCM(mergedAudio)
          const base64Audio = arrayBufferToBase64(pcmBuffer)

          resolve({
            audioData: base64Audio,
            len: pcmBuffer.byteLength
          })
        }, 3000)
      })
      .catch(error => {
        reject(error)
      })
  })
}

// 开始录音并识别
export async function startVoiceRecognition(
  onStart: () => void,
  onStop: () => void
): Promise<string> {
  onStart()

  try {
    const { audioData, len } = await recordAudio()
    onStop()
    const text = await recognizeSpeech(audioData, len)
    return text
  } catch (error) {
    onStop()
    throw error
  }
}
