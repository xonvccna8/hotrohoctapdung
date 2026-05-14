import { useEffect, useMemo, useRef, useState } from "react";
import { ArrowLeft, Volume2 } from "lucide-react";
import { Difficulty, questionsFor } from "../data.js";
import { applyAnswer } from "../petLogic.js";
import { playCorrect, playWrong } from "../audio.js";
import VillageBackground from "../components/VillageBackground.jsx";
import PetArt from "../components/PetArt.jsx";
import { CircleButton, ProgressBar, GrowthMeter } from "../components/SharedUI.jsx";

export default function GameScreen({ config, difficulty, petState, setPetState, onBack, onFinish }) {
  const allQuestions = useMemo(
    () => questionsFor(config.id, difficulty),
    [config.id, difficulty],
  );

  // Current round questions (first time: all; retry: only wrong ones)
  const [roundQuestions, setRoundQuestions] = useState(allQuestions);
  const [questionIndex, setQuestionIndex] = useState(0);
  const [selectedAnswer, setSelectedAnswer] = useState(null);
  const [answerWasCorrect, setAnswerWasCorrect] = useState(null);
  const [feedbackMessage, setFeedbackMessage] = useState("");
  const [correctCount, setCorrectCount] = useState(0);
  const [wrongQuestions, setWrongQuestions] = useState([]);
  const [showRetry, setShowRetry] = useState(false);
  const [retryRound, setRetryRound] = useState(0);
  const timeoutRef = useRef();
  const question = roundQuestions[questionIndex];

  useEffect(
    () => () => { if (timeoutRef.current) window.clearTimeout(timeoutRef.current); },
    [],
  );

  function chooseAnswer(index) {
    if (selectedAnswer !== null) return;
    const correct = index === question.correct;
    const nextCorrectCount = correct ? correctCount + 1 : correctCount;
    const message = correct
      ? correctPraise(petState.name, nextCorrectCount)
      : encouragement(petState.name);

    if (correct) {
      setCorrectCount(nextCorrectCount);
      playCorrect(message);
    } else {
      setWrongQuestions((prev) => [...prev, question]);
      playWrong(message);
    }

    setSelectedAnswer(index);
    setAnswerWasCorrect(correct);
    setFeedbackMessage(message);
    setPetState((state) => applyAnswer(state, correct, config.id));

    timeoutRef.current = window.setTimeout(() => {
      if (questionIndex === roundQuestions.length - 1) {
        // End of round
        const newWrong = [...wrongQuestions, ...(correct ? [] : [question])];
        // Remove duplicates by id
        const uniqueWrong = correct ? wrongQuestions : newWrong;
        if (uniqueWrong.length > 0) {
          // Has wrong answers -> show retry screen
          setShowRetry(true);
        } else {
          // All correct -> finish!
          onFinish(nextCorrectCount, allQuestions.length);
        }
      } else {
        setQuestionIndex((v) => v + 1);
        setSelectedAnswer(null);
        setAnswerWasCorrect(null);
        setFeedbackMessage("");
      }
    }, 1700);
  }

  function startRetry() {
    setRoundQuestions(wrongQuestions);
    setWrongQuestions([]);
    setQuestionIndex(0);
    setSelectedAnswer(null);
    setAnswerWasCorrect(null);
    setFeedbackMessage("");
    setShowRetry(false);
    setRetryRound((r) => r + 1);
  }

  if (showRetry) {
    return (
      <VillageBackground accent={config.gradient[1]}>
        <div className="screen retry-screen">
          <div className="retry-panel">
            <h1>📝 Còn {wrongQuestions.length} câu sai</h1>
            <p>Em cần làm lại các câu sai cho đúng hết nhé!</p>
            <PetArt petState={petState} mood="HUNGRY" />
            <div className="retry-list">
              {wrongQuestions.map((q, i) => (
                <div key={q.id} className="retry-item">
                  <span className="retry-num">{i + 1}</span>
                  <span className="retry-text">{q.text}</span>
                  <span className="retry-answer">Đáp án: {q.options[q.correct]}</span>
                </div>
              ))}
            </div>
            <button className="primary-button large" onClick={startRetry}>
              🔄 Làm lại câu sai
            </button>
          </div>
        </div>
      </VillageBackground>
    );
  }

  return (
    <VillageBackground accent={config.gradient[1]}>
      <div className="screen game-screen">
        <div className="game-top-bar">
          <CircleButton label="Quay lại" onClick={onBack}>
            <ArrowLeft size={22} />
          </CircleButton>
          <div className="game-progress-card">
            <h1>{config.gameName} {retryRound > 0 ? `(Lần ${retryRound + 1})` : ""}</h1>
            <ProgressBar value={(questionIndex + 1) / roundQuestions.length} color="#F97316" />
          </div>
          <div className="round-counter">
            <strong>{questionIndex + 1}/{roundQuestions.length}</strong>
            <span>💪 {petState.health}</span>
          </div>
        </div>

        <section className="game-arena">
          <div className="path-row" aria-hidden="true">
            {roundQuestions.map((_, index) => (
              <span key={index} className={index <= questionIndex ? "active" : ""}>
                {index <= questionIndex ? config.sceneIcon : "•"}
              </span>
            ))}
          </div>

          <div className="game-pet-wrap">
            <PetArt
              petState={petState}
              mood={
                answerWasCorrect === true ? "DANCING"
                : answerWasCorrect === false ? "HUNGRY"
                : "IDLE"
              }
              bounce={answerWasCorrect === true}
            />
          </div>

          <GrowthMeter bodySize={petState.bodySize} />

          {selectedAnswer !== null && (
            <div className={`feedback-burst ${answerWasCorrect ? "correct" : "wrong"}`}>
              <strong>
                {answerWasCorrect
                  ? "🎉 +10 EXP • +18 lớn • Lớn lên!"
                  : "🌱 -12 nhỏ • Cố lên nhé!"}
              </strong>
              <span>{feedbackMessage}</span>
            </div>
          )}

          <article className="question-card">
            <div>
              <span className="question-icon">{question.icon}</span>
              <button className="speaker-button" aria-label="Nghe câu hỏi">
                <Volume2 size={22} />
              </button>
            </div>
            <h2>{question.text}</h2>
            {answerWasCorrect === false && question.explanation && (
              <p>{question.explanation}</p>
            )}
          </article>
        </section>

        <section className="answer-list">
          {question.options.map((option, index) => {
            const chosen = selectedAnswer !== null;
            const isCorrectOption = question.correct === index;
            const isSelected = selectedAnswer === index;
            return (
              <button
                key={option}
                className={[
                  "answer-button",
                  chosen && isCorrectOption ? "correct" : "",
                  chosen && isSelected && !isCorrectOption ? "wrong" : "",
                ].filter(Boolean).join(" ")}
                disabled={chosen}
                onClick={() => chooseAnswer(index)}
              >
                {option}
              </button>
            );
          })}
        </section>
      </div>
    </VillageBackground>
  );
}

function correctPraise(petName, nextCorrectCount) {
  const messages = [
    `Đúng rồi! ${petName} phồng má lớn thêm rồi!`,
    `Hay quá! ${petName} ăn sao và cao thêm một khúc!`,
    `Chuẩn luôn! ${petName} lớn nhanh như thổi!`,
    `Giỏi lắm! ${petName} cười toe và nhảy múa rồi!`,
    `Tuyệt vời! ${petName} vừa được nuôi lớn thêm!`,
  ];
  return messages[Math.max(0, nextCorrectCount - 1) % messages.length];
}

function encouragement(petName) {
  const messages = [
    `${petName} kêu đói rồi, học tiếp lấy đồ ăn nhé!`,
    `Suýt đúng rồi, ${petName} chờ em cứu đói!`,
    `${petName} nói: cố thêm tí nữa, bụng réo rồi!`,
    "Bình tĩnh nhé, làm đúng câu sau để cho ăn!",
    `Sai nhẹ thôi, ${petName} vẫn tin em!`,
  ];
  return messages[Math.floor(Math.random() * messages.length)];
}
