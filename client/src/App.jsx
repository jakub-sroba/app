import { useEffect, useState } from 'react'
import { getCurrentUser, loginUser, logoutUser, registerUser } from './api'
import TestPage from './TestPage'

const BUTTON_STYLE = {
  padding: '5px 12px',
  border: '1px solid #999',
  borderRadius: '4px',
  backgroundColor: '#f5f5f5',
  color: '#111',
  cursor: 'pointer',
}

const PAGE_STYLE = {
  maxWidth: '720px',
  margin: '32px auto',
  padding: '0 16px',
  fontFamily: 'system-ui, sans-serif',
  lineHeight: 1.5,
}

function AuthForm({ title, submitLabel, onSubmit, message, error, footer }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')

  async function handleSubmit(e) {
    e.preventDefault()
    await onSubmit(username, password)
  }

  return (
    <div>
      <h1>{title}</h1>
      {message && <p>{message}</p>}
      {error && <p>{error}</p>}
      <form onSubmit={handleSubmit}>
        <div style={{ marginBottom: '10px' }}>
          <label htmlFor="username">Username: </label>
          <input
            id="username"
            type="text"
            style={{ padding: '4px 8px' }}
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
        </div>
        <div style={{ marginBottom: '12px' }}>
          <label htmlFor="password">Password: </label>
          <input
            id="password"
            type="password"
            style={{ padding: '4px 8px' }}
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
          />
        </div>
        <button type="submit" style={BUTTON_STYLE}>
          {submitLabel}
        </button>
      </form>
      {footer}
    </div>
  )
}

function App() {
  const [path, setPath] = useState(() => window.location.pathname)
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')

  function navigate(nextPath, nextMessage = '') {
    if (window.location.pathname !== nextPath) {
      window.history.pushState({}, '', nextPath)
    }
    setPath(nextPath)
    setError('')
    setMessage(nextMessage)
  }

  useEffect(() => {
    const onPopState = () => {
      setPath(window.location.pathname)
      setError('')
    }
    window.addEventListener('popstate', onPopState)
    return () => window.removeEventListener('popstate', onPopState)
  }, [])

  useEffect(() => {
    getCurrentUser()
      .then((data) => setUser(data))
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
  }, [])

  async function handleLogin(username, password) {
    setError('')
    setMessage('')
    try {
      const data = await loginUser(username, password)
      setUser(data)
      navigate('/')
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleRegister(username, password) {
    setError('')
    setMessage('')
    try {
      await registerUser(username, password)
      navigate('/login', 'Registration successful. You can log in now.')
    } catch (err) {
      setError(err.message)
    }
  }

  async function handleLogout() {
    try {
      await logoutUser()
    } finally {
      setUser(null)
      navigate('/login', 'You have been logged out.')
    }
  }

  if (loading) {
    return (
      <div style={PAGE_STYLE}>
        <p>Loading...</p>
      </div>
    )
  }

  if (path === '/login') {
    return (
      <div style={PAGE_STYLE}>
        <AuthForm
          title="Login"
          submitLabel="Login"
          onSubmit={handleLogin}
          message={message}
          error={error}
          footer={
            <p style={{ marginTop: '14px' }}>
              No account?{' '}
              <a
                href="/register"
                onClick={(e) => {
                  e.preventDefault()
                  navigate('/register')
                }}
              >
                Register
              </a>
            </p>
          }
        />
      </div>
    )
  }

  if (path === '/register') {
    return (
      <div style={PAGE_STYLE}>
        <AuthForm
          title="Register"
          submitLabel="Register"
          onSubmit={handleRegister}
          message={message}
          error={error}
          footer={
            <p style={{ marginTop: '14px' }}>
              Already have an account?{' '}
              <a
                href="/login"
                onClick={(e) => {
                  e.preventDefault()
                  navigate('/login')
                }}
              >
                Login
              </a>
            </p>
          }
        />
      </div>
    )
  }

  if (path === '/test') {
    if (!user) {
      return (
        <div style={PAGE_STYLE}>
          <p>You must be logged in to take the test.</p>
          <a
            href="/login"
            onClick={(e) => {
              e.preventDefault()
              navigate('/login')
            }}
          >
            Login
          </a>
        </div>
      )
    }
    return (
      <div style={PAGE_STYLE}>
        <TestPage onNavigateHome={() => navigate('/')} />
      </div>
    )
  }

  return (
    <div style={PAGE_STYLE}>
      {user ? (
        <>
          <h1>Welcome, {user.username}!</h1>
          <p>You are authenticated.</p>
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <a
              href="/test"
              onClick={(e) => {
                e.preventDefault()
                navigate('/test')
              }}
            >
              Spustiť test
            </a>
            <button type="button" style={BUTTON_STYLE} onClick={handleLogout}>
              Logout
            </button>
          </div>
        </>
      ) : (
        <>
          <h1>App</h1>
          <p>You are not logged in.</p>
          <p>
            <a
              href="/login"
              onClick={(e) => {
                e.preventDefault()
                navigate('/login')
              }}
            >
              Login
            </a>
            {' | '}
            <a
              href="/register"
              onClick={(e) => {
                e.preventDefault()
                navigate('/register')
              }}
            >
              Register
            </a>
          </p>
        </>
      )}
    </div>
  )
}

export default App
