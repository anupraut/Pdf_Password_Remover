import { useState } from 'react'
import './index.css'

function App() {
  const [file, setFile] = useState(null)
  const [password, setPassword] = useState('')
  const [loading, setLoading] = useState(false)
  const [status, setStatus] = useState(null) // { type: 'success' | 'error', message: string, downloadUrl?: string }

  const handleFileChange = (e) => {
    if (e.target.files) {
      setFile(e.target.files[0])
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!file || !password) {
      setStatus({ type: 'error', message: 'Please provide both file and password.' })
      return
    }

    setLoading(true)
    setStatus(null)

    const formData = new FormData()
    formData.append('file', file)
    formData.append('password', password)

    try {
      const response = await fetch('http://localhost:8080/api/unlock', {
        method: 'POST',
        body: formData,
      })

      if (response.ok) {
        const blob = await response.blob()
        const url = window.URL.createObjectURL(blob)
        const contentDisposition = response.headers.get('Content-Disposition')
        let filename = 'unlocked.pdf'
        if (contentDisposition) {
          const match = contentDisposition.match(/filename="?([^"]+)"?/)
          if (match && match[1]) filename = match[1]
        }

        setStatus({
          type: 'success',
          message: 'Password removed successfully!',
          downloadUrl: url,
          filename: filename
        })
      } else {
        setStatus({ type: 'error', message: 'Failed to remove password. Check if password is correct.' })
      }
    } catch (error) {
      console.error(error)
      setStatus({ type: 'error', message: 'Server error. Ensure backend is running.' })
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="container">
      <div className="card">
        <h1>PDF Unlocker</h1>
        <p style={{ marginBottom: '2rem', color: '#a1a1aa' }}>Remove passwords from your PDF files securely.</p>

        <form onSubmit={handleSubmit}>
          <div className="input-group">
            <label>Select PDF File</label>
            <input
              type="file"
              accept=".pdf"
              onChange={handleFileChange}
            />
          </div>

          <div className="input-group">
            <label>PDF Password</label>
            <input
              type="password"
              placeholder="Enter file password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </div>

          <button
            type="submit"
            className="btn-primary"
            disabled={loading}
          >
            {loading ? 'Unlocking...' : 'Unlock PDF'}
          </button>
        </form>

        {status && (
          <div className={status.type === 'success' ? 'status-message' : 'error-message'}>
            {status.message}
            {status.type === 'success' && status.downloadUrl && (
              <div style={{ marginTop: '10px' }}>
                <a
                  href={status.downloadUrl}
                  download={status.filename}
                  className="btn-primary"
                  style={{ display: 'inline-block', width: 'auto', padding: '8px 20px', fontSize: '0.9rem', textDecoration: 'none', marginTop: '5px' }}
                >
                  Download Unlocked PDF
                </a>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  )
}

export default App
