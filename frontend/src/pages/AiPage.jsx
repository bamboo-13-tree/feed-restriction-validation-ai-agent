import { useEffect, useRef, useState } from 'react'
import { chatWithAi, getApiErrorMessage } from '../api/api.js'

const suggestions = [
  '상품 목록을 보여줘.',
  'Lot 목록을 보여줘.',
  '현재 가용 재고를 알려줘.',
  '재고 이동 내역을 알려줘.',
]

function AiPage({ business }) {
  const requestVersion = useRef(0)
  const [question, setQuestion] = useState('')
  const [messages, setMessages] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    requestVersion.current += 1
    setQuestion('')
    setMessages([])
    setLoading(false)
    setError('')
  }, [business.business_id])

  useEffect(() => () => {
    requestVersion.current += 1
  }, [])

  const submitQuestion = async (event) => {
    event?.preventDefault()
    const normalizedQuestion = question.trim()

    if (normalizedQuestion === '') {
      setError('질문을 입력해 주세요.')
      return
    }

    if (normalizedQuestion.length > 500) {
      setError('질문은 500자를 초과할 수 없습니다.')
      return
    }

    const currentVersion = requestVersion.current + 1
    requestVersion.current = currentVersion
    setLoading(true)
    setError('')

    try {
      const response = await chatWithAi(
          business.business_id,
          normalizedQuestion,
      )

      if (requestVersion.current !== currentVersion) return

      setMessages([
        {
          question: response.data.question,
          answer: response.data.answer,
          action: response.data.action,
        },
      ])
      setQuestion('')
    } catch (requestError) {
      if (requestVersion.current === currentVersion) {
        setError(getApiErrorMessage(requestError))
      }
    } finally {
      if (requestVersion.current === currentVersion) {
        setLoading(false)
      }
    }
  }

  const chooseSuggestion = (suggestion) => {
    if (!loading) {
      setQuestion(suggestion)
      setError('')
    }
  }

  const changeQuestion = (event) => {
    const value = event.target.value

    if (value.length > 500) {
      setQuestion(value.slice(0, 500))
      setError('질문은 500자를 초과할 수 없습니다.')
      return
    }

    setQuestion(value)
    setError('')
  }

  return (
      <div>
        <div className="page-heading">
          <div>
            <p className="app-eyebrow">AI ASSISTANT</p>
            <h2>AI 업무 지원</h2>
          </div>
          <p>Oracle 조회 데이터와 출고 사전 검증 결과를 기반으로 답변합니다.</p>
        </div>

        <section className="content-card ai-notice mb-4">
          AI는 데이터를 변경하지 않습니다. 공급 제한과 출고 확정은 기존 업무 화면에서 직접 처리해 주세요.
        </section>

        <section className="content-card mb-4">
          <h3 className="h6 mb-3">추천 질문</h3>

          <div className="ai-suggestions">
            {suggestions.map((suggestion) => (
                <button
                    type="button"
                    className="btn btn-sm btn-outline-secondary"
                    disabled={loading}
                    key={suggestion}
                    onClick={() => chooseSuggestion(suggestion)}
                >
                  {suggestion}
                </button>
            ))}
          </div>

          <form className="ai-question-form" onSubmit={submitQuestion}>
            <label className="form-label" htmlFor="ai-question">
              질문
            </label>

            <textarea
                id="ai-question"
                className="form-control"
                rows="4"
                value={question}
                disabled={loading}
                placeholder="상품, Lot, 재고 또는 출고 업무를 질문해 주세요."
                onChange={changeQuestion}
            />

            <div className="ai-form-footer">
              <span>{question.length} / 500</span>

              <button
                  className="btn btn-primary"
                  disabled={loading}
                  type="submit"
              >
                {loading ? '답변 생성 중...' : '질문 보내기'}
              </button>
            </div>
          </form>
        </section>

        {error && (
            <div className="alert alert-danger">
              {error}
            </div>
        )}

        <section className="ai-conversation" aria-live="polite">
          {messages.length === 0 && !loading && (
              <div className="content-card empty-cell">
                아직 질문 내역이 없습니다.
              </div>
          )}

          {messages.map((message, index) => (
              <article
                  className="content-card ai-message"
                  key={`${index}-${message.question}`}
              >
                <div className="ai-question">
                  <span>질문</span>
                  <p>{message.question}</p>
                </div>

                <div className="ai-answer">
                  <span>답변</span>
                  <p>{message.answer}</p>
                </div>

                <div className="ai-actions">
                  <span>사용 Action</span>

                  {message.action ? (
                      <code>{message.action}</code>
                  ) : (
                      <small>없음</small>
                  )}
                </div>
              </article>
          ))}

          {loading && (
              <div className="content-card ai-loading">
                실제 업무 데이터를 조회하고 답변을 생성하고 있습니다.
              </div>
          )}
        </section>
      </div>
  )
}

export default AiPage