/**
 * AES-GCM 加密工具 - 用于本地安全存储API密钥
 * 使用 Web Crypto API (SubtleCrypto)，无需额外依赖
 */

const STORAGE_KEY = 'ai_config_encrypted'
const ENC_ALGO = 'AES-GCM'
const KEY_ALGO = 'PBKDF2'
const ITERATIONS = 200000
const KEY_LENGTH = 256

// 内建派生密钥的种子（与用户token混合增强安全性）
function getDerivationSeed() {
  const token = localStorage.getItem('token') || ''
  return 'novel-ai-secure-salt-v1-' + token.substring(0, 16)
}

async function deriveKey(salt) {
  const enc = new TextEncoder()
  const baseKey = await crypto.subtle.importKey(
    'raw',
    enc.encode(getDerivationSeed()),
    KEY_ALGO,
    false,
    ['deriveKey']
  )
  return crypto.subtle.deriveKey(
    {
      name: KEY_ALGO,
      salt: enc.encode(salt),
      iterations: ITERATIONS,
      hash: 'SHA-256'
    },
    baseKey,
    { name: ENC_ALGO, length: KEY_LENGTH },
    false,
    ['encrypt', 'decrypt']
  )
}

function arrayBufferToBase64(buffer) {
  const bytes = new Uint8Array(buffer)
  let binary = ''
  bytes.forEach(b => binary += String.fromCharCode(b))
  return btoa(binary)
}

function base64ToArrayBuffer(base64) {
  const binary = atob(base64)
  const bytes = new Uint8Array(binary.length)
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i)
  }
  return bytes.buffer
}

/**
 * 加密并保存AI配置到localStorage
 */
export async function saveAIConfig(config) {
  const salt = crypto.randomUUID()
  const key = await deriveKey(salt)
  const iv = crypto.getRandomValues(new Uint8Array(12))
  const enc = new TextEncoder()
  const ciphertext = await crypto.subtle.encrypt(
    { name: ENC_ALGO, iv },
    key,
    enc.encode(JSON.stringify(config))
  )
  const stored = {
    salt,
    iv: arrayBufferToBase64(iv),
    data: arrayBufferToBase64(ciphertext)
  }
  localStorage.setItem(STORAGE_KEY, JSON.stringify(stored))
}

/**
 * 从localStorage解密并读取AI配置
 * @returns {Promise<{apiKey:string, endpoint:string, model:string}|null>}
 */
export async function loadAIConfig() {
  const raw = localStorage.getItem(STORAGE_KEY)
  if (!raw) return null
  try {
    const { salt, iv, data } = JSON.parse(raw)
    const key = await deriveKey(salt)
    const decrypted = await crypto.subtle.decrypt(
      { name: ENC_ALGO, iv: new Uint8Array(base64ToArrayBuffer(iv)) },
      key,
      base64ToArrayBuffer(data)
    )
    return JSON.parse(new TextDecoder().decode(decrypted))
  } catch {
    localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

/**
 * 删除已保存的AI配置
 */
export function removeAIConfig() {
  localStorage.removeItem(STORAGE_KEY)
}

/**
 * 检查是否已配置AI
 */
export function hasAIConfig() {
  return !!localStorage.getItem(STORAGE_KEY)
}
