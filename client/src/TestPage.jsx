import { useEffect, useState } from 'react'
import {
  createQuestionComment,
  getQuestionComments,
  getTest,
  getTests,
} from './api'

const CORRECT_STYLE = {
  backgroundColor: '#dcfce7',
  color: '#14532d',
}

const INCORRECT_STYLE = {
  backgroundColor: '#fee2e2',
  color: '#7f1d1d',
}

const BUTTON_STYLE = {
  padding: '5px 12px',
  border: '1px solid #999',
  borderRadius: '4px',
  backgroundColor: '#f5f5f5',
  color: '#111',
  cursor: 'pointer',
}

const COMMENT_TEXT_STYLE = {
  margin: '4px 0 0 0',
  whiteSpace: 'pre-wrap',
  overflowWrap: 'anywhere',
  wordBreak: 'break-word',
}

function formatCommentDate(isoString) {
  if (!isoString) return ''
  return new Intl.DateTimeFormat('sk-SK', {
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(isoString))
}

function sortComments(comments, order) {
  return [...comments].sort((a, b) => {
    const timeDiff =
      new Date(a.createdAt).getTime() - new Date(b.createdAt).getTime()
    const diff = timeDiff !== 0 ? timeDiff : a.id - b.id
    return order === 'oldest' ? diff : -diff
  })
}

function TestPage({
  testId,
  onSelectTest,
  onNavigateToTests,
  onNavigateHome,
}) {
  const [tests, setTests] = useState([])
  const [testName, setTestName] = useState('')
  const [questions, setQuestions] = useState([])
  const [answers, setAnswers] = useState({})
  const [submitted, setSubmitted] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const [commentsByQuestion, setCommentsByQuestion] = useState({})
  const [commentSortByQuestion, setCommentSortByQuestion] = useState({})
  const [loadingComments, setLoadingComments] = useState({})
  const [commentInputs, setCommentInputs] = useState({})
  const [commentErrors, setCommentErrors] = useState({})

  useEffect(() => {
    setLoading(true)
    setError('')
    setAnswers({})
    setSubmitted(false)
    setCommentsByQuestion({})
    setCommentSortByQuestion({})
    setCommentInputs({})
    setCommentErrors({})

    if (testId == null) {
      getTests()
        .then((data) => {
          setTests(data)
          setTestName('')
          setQuestions([])
        })
        .catch((err) => setError(err.message))
        .finally(() => setLoading(false))
      return
    }

    getTest(testId)
      .then((data) => {
        setTestName(data.name)
        setQuestions(data.questions || [])
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [testId])

  function handleAnswer(statementId, value) {
    setAnswers((prev) => ({ ...prev, [statementId]: value }))
  }

  function handleSubmit(e) {
    e.preventDefault()
    setSubmitted(true)
  }

  function handleReset() {
    setAnswers({})
    setSubmitted(false)
    setCommentsByQuestion({})
    setCommentInputs({})
    setCommentErrors({})
  }

  async function handleLoadComments(questionId) {
    setLoadingComments((prev) => ({ ...prev, [questionId]: true }))
    setCommentErrors((prev) => ({ ...prev, [questionId]: '' }))
    try {
      const data = await getQuestionComments(questionId)
      setCommentsByQuestion((prev) => ({ ...prev, [questionId]: data }))
    } catch (err) {
      setCommentErrors((prev) => ({ ...prev, [questionId]: err.message }))
    } finally {
      setLoadingComments((prev) => ({ ...prev, [questionId]: false }))
    }
  }

  async function handleAddComment(questionId) {
    const content = (commentInputs[questionId] || '').trim()
    if (!content) return

    setCommentErrors((prev) => ({ ...prev, [questionId]: '' }))
    try {
      const created = await createQuestionComment(questionId, content)
      setCommentsByQuestion((prev) => ({
        ...prev,
        [questionId]: [...(prev[questionId] || []), created],
      }))
      setCommentInputs((prev) => ({ ...prev, [questionId]: '' }))
    } catch (err) {
      setCommentErrors((prev) => ({ ...prev, [questionId]: err.message }))
    }
  }

  const allStatements = questions.flatMap((q) => q.statements)
  const correctCount = allStatements.filter(
    (s) => answers[s.id] === s.isTrue,
  ).length

  if (loading) {
    return <p>Loading test...</p>
  }

  if (testId == null) {
    return (
      <div>
        <h1>Testy</h1>
        <p style={{ marginBottom: '20px' }}>
          <a
            href="/"
            onClick={(e) => {
              e.preventDefault()
              onNavigateHome()
            }}
          >
            Back to Home
          </a>
        </p>

        {error && <p>{error}</p>}
        {!error && tests.length === 0 && <p>Žiadne testy nie sú k dispozícii.</p>}
        {!error && tests.length > 0 && (
          <ul style={{ listStyle: 'none', paddingLeft: 0 }}>
            {tests.map((test) => (
              <li key={test.id} style={{ marginBottom: '10px' }}>
                <a
                  href={`/test/${test.id}`}
                  onClick={(e) => {
                    e.preventDefault()
                    onSelectTest(test.id)
                  }}
                >
                  {test.name}
                </a>
              </li>
            ))}
          </ul>
        )}
      </div>
    )
  }

  return (
    <div>
      <h1>{testName || 'Test'}</h1>
      <p style={{ marginBottom: '20px' }}>
        <a
          href="/"
          onClick={(e) => {
            e.preventDefault()
            onNavigateHome()
          }}
        >
          Back to Home
        </a>
        {' | '}
        <a
          href="/test"
          onClick={(e) => {
            e.preventDefault()
            onNavigateToTests()
          }}
        >
          Všetky testy
        </a>
      </p>

      {error && <p>{error}</p>}

      {!error && questions.length === 0 && <p>No questions found.</p>}

      {questions.length > 0 && (
        <form onSubmit={handleSubmit}>
          {questions.map((question, qIndex) => {
            const comments = commentsByQuestion[question.id]
            const sortOrder = commentSortByQuestion[question.id] || 'newest'
            const sortedComments = comments
              ? sortComments(comments, sortOrder)
              : null
            const isLoadingComments = Boolean(loadingComments[question.id])
            const commentError = commentErrors[question.id]

            return (
              <div
                key={question.id}
                style={{
                  marginBottom: '28px',
                  paddingBottom: '20px',
                  borderBottom: '1px solid #ddd',
                }}
              >
                <h3 style={{ marginBottom: '10px' }}>
                  {qIndex + 1}. {question.prompt}
                </h3>
                <ul style={{ listStyle: 'none', paddingLeft: 0, margin: 0 }}>
                  {question.statements.map((statement) => {
                    const selected = answers[statement.id]
                    const isCorrect = selected === statement.isTrue
                    const resultStyle = submitted
                      ? isCorrect
                        ? CORRECT_STYLE
                        : INCORRECT_STYLE
                      : undefined

                    return (
                      <li
                        key={statement.id}
                        style={{
                          ...resultStyle,
                          display: 'flex',
                          alignItems: 'baseline',
                          gap: '12px',
                          padding: '5px 8px',
                          marginBottom: '4px',
                          borderRadius: '4px',
                        }}
                      >
                        <span style={{ whiteSpace: 'nowrap' }}>
                          <label style={{ marginRight: '8px', cursor: 'pointer' }}>
                            <input
                              type="radio"
                              name={`statement-${statement.id}`}
                              checked={selected === true}
                              disabled={submitted}
                              onChange={() => handleAnswer(statement.id, true)}
                            />{' '}
                            True
                          </label>
                          <label style={{ cursor: 'pointer' }}>
                            <input
                              type="radio"
                              name={`statement-${statement.id}`}
                              checked={selected === false}
                              disabled={submitted}
                              onChange={() => handleAnswer(statement.id, false)}
                            />{' '}
                            False
                          </label>
                        </span>
                        <span>{statement.text}</span>
                      </li>
                    )
                  })}
                </ul>

                <div style={{ marginTop: '12px' }}>
                  <button
                    type="button"
                    style={BUTTON_STYLE}
                    disabled={isLoadingComments}
                    onClick={() => handleLoadComments(question.id)}
                  >
                    {isLoadingComments ? 'Načítavam...' : 'Načítať komentáre'}
                  </button>

                  {commentError && <p>{commentError}</p>}

                  {sortedComments && (
                    <div style={{ marginTop: '10px', maxWidth: '100%' }}>
                      <div
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          gap: '8px',
                          marginBottom: '8px',
                        }}
                      >
                        <label htmlFor={`sort-${question.id}`}>Zoradiť:</label>
                        <select
                          id={`sort-${question.id}`}
                          value={sortOrder}
                          onChange={(e) =>
                            setCommentSortByQuestion((prev) => ({
                              ...prev,
                              [question.id]: e.target.value,
                            }))
                          }
                          style={{ padding: '4px 8px' }}
                        >
                          <option value="newest">Od najnovších</option>
                          <option value="oldest">Od najstarších</option>
                        </select>
                      </div>

                      {sortedComments.length === 0 ? (
                        <p style={{ margin: '6px 0' }}>Žiadne komentáre.</p>
                      ) : (
                        <ul
                          style={{
                            paddingLeft: '18px',
                            margin: '8px 0',
                            maxWidth: '100%',
                          }}
                        >
                          {sortedComments.map((comment) => (
                            <li
                              key={comment.id}
                              style={{
                                marginBottom: '10px',
                                minWidth: 0,
                                maxWidth: '100%',
                              }}
                            >
                              <div>
                                <span
                                  style={{ color: '#555', marginRight: '6px' }}
                                >
                                  [{formatCommentDate(comment.createdAt)}]
                                </span>
                                <strong>{comment.author}</strong>
                              </div>
                              <p style={COMMENT_TEXT_STYLE}>
                                {comment.content}
                              </p>
                            </li>
                          ))}
                        </ul>
                      )}

                      <div
                        style={{
                          display: 'flex',
                          flexDirection: 'column',
                          gap: '8px',
                          marginTop: '8px',
                        }}
                      >
                        <textarea
                          rows={3}
                          placeholder="Napíš komentár..."
                          style={{
                            padding: '6px 8px',
                            width: '100%',
                            boxSizing: 'border-box',
                            fontFamily: 'inherit',
                            resize: 'vertical',
                          }}
                          value={commentInputs[question.id] || ''}
                          onChange={(e) =>
                            setCommentInputs((prev) => ({
                              ...prev,
                              [question.id]: e.target.value,
                            }))
                          }
                        />
                        <div>
                          <button
                            type="button"
                            style={BUTTON_STYLE}
                            onClick={() => handleAddComment(question.id)}
                          >
                            Pridať komentár
                          </button>
                        </div>
                      </div>
                    </div>
                  )}
                </div>
              </div>
            )
          })}

          {!submitted ? (
            <button type="submit" style={BUTTON_STYLE}>
              Vyhodnotiť test
            </button>
          ) : (
            <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
              <p style={{ margin: 0, fontWeight: 'bold' }}>
                Score: {correctCount} / {allStatements.length}
              </p>
              <button type="button" style={BUTTON_STYLE} onClick={handleReset}>
                Skúsiť znova
              </button>
            </div>
          )}
        </form>
      )}
    </div>
  )
}

export default TestPage
