//DEPS org.springframework.boot:spring-boot-starter-web:3.3.5
//JAVA 21
// Run with JBang:  jbang QuizApp.java      then open http://localhost:8080
package com.example.quiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@SpringBootApplication(scanBasePackages = "com.example.quiz.nothing")
@Import({QuizApp.QuizService.class, QuizApp.QuizController.class, QuizApp.PageController.class})
public class QuizApp {

    public static void main(String[] args) {
        SpringApplication.run(QuizApp.class, args);
    }

    /* =====================================================================
     *  DOMAIN & DTOs
     * ===================================================================== */

    /** Stored question. The correct answer index is never sent to the browser until checked. */
    public record Question(Long id, String category, String difficulty, String text,
                           List<String> options, int answerIndex, String explanation) {}

    public record QuestionView(Long id, String category, String difficulty, String text,
                               List<String> options) {}

    public record CheckRequest(Long questionId, int selectedIndex) {}

    public record CheckResponse(boolean correct, int correctIndex, String explanation) {}

    /* =====================================================================
     *  QUESTION BANK
     *  q(id, category, difficulty, text, explanation, correctAnswer, wrongAnswers...)
     *  Options are shuffled automatically, so just write the right answer first.
     * ===================================================================== */

    static Question q(long id, String category, String difficulty, String text,
                      String explanation, String correct, String... wrong) {
        List<String> opts = new ArrayList<>();
        opts.add(correct);
        opts.addAll(List.of(wrong));
        Collections.shuffle(opts);
        return new Question(id, category, difficulty, text, List.copyOf(opts), opts.indexOf(correct), explanation);
    }

    static final List<Question> QUESTIONS = List.of(

        /* ---------------- Java Basics ---------------- */
        q(1, "Java Basics", "easy",
            "Which keyword is used to make one class inherit from another?",
            "A class uses extends to inherit from another class. implements is used for interfaces.",
            "extends", "implements", "inherits", "super"),
        q(2, "Java Basics", "easy",
            "What is the default value of an uninitialized int instance field?",
            "Numeric instance fields default to 0. Only object references default to null.",
            "0", "null", "undefined", "-1"),
        q(3, "Java Basics", "easy",
            "Which of these is NOT a primitive type in Java?",
            "String is a class in java.lang, not a primitive. The primitives are byte, short, int, long, float, double, char and boolean.",
            "String", "int", "boolean", "char"),
        q(4, "Java Basics", "easy",
            "What is the size of an int in Java?",
            "int is always 32 bits (4 bytes) in Java, regardless of the platform.",
            "32 bits", "16 bits", "64 bits", "8 bits"),
        q(5, "Java Basics", "easy",
            "What is the output of System.out.println(7 / 2)?",
            "Integer division drops the fractional part, so 7 / 2 gives 3.",
            "3", "3.5", "4", "3.0"),
        q(6, "Java Basics", "easy",
            "What is the output of System.out.println(10 % 3)?",
            "The % operator returns the remainder. 10 divided by 3 leaves 1.",
            "1", "3", "0", "3.33"),
        q(7, "Java Basics", "medium",
            "What does == compare when used on two String objects?",
            "== compares references, meaning whether both point to the same object. Use equals() to compare contents.",
            "Object references", "Character contents only", "String length only", "Hash codes only"),
        q(8, "Java Basics", "medium",
            "Which keyword declares a value that cannot be reassigned?",
            "final prevents reassignment. Combine it with static for class-level constants.",
            "final", "const", "readonly", "static"),
        q(9, "Java Basics", "medium",
            "Is Java pass-by-value or pass-by-reference?",
            "Java is always pass-by-value. For objects, the copied value is the reference, so a method can change the object but cannot change which object the caller's variable points to.",
            "Always pass-by-value", "Always pass-by-reference", "Pass-by-reference for objects only", "Depends on the method"),
        q(10, "Java Basics", "medium",
            "Which is a valid Java identifier?",
            "Identifiers can contain letters, digits, underscore and dollar sign, but cannot start with a digit or be a reserved keyword.",
            "total_2", "2ndValue", "class", "my-var"),
        q(11, "Java Basics", "hard",
            "What is the value of 'A' + 1 in Java?",
            "char values are numeric (Unicode). 'A' is 65, so 'A' + 1 is the int 66.",
            "66", "B", "A1", "65"),

        /* ---------------- OOP ---------------- */
        q(12, "OOP", "easy",
            "Which OOP principle hides internal state behind methods?",
            "Encapsulation keeps fields private and exposes them only through controlled methods.",
            "Encapsulation", "Polymorphism", "Inheritance", "Overloading"),
        q(13, "OOP", "medium",
            "Which keyword refers to the parent class constructor or members?",
            "super calls the parent's constructor or accesses its members. this refers to the current object.",
            "super", "this", "parent", "base"),
        q(14, "OOP", "medium",
            "How many classes can a Java class extend directly?",
            "Java supports single class inheritance only. A class can implement any number of interfaces instead.",
            "Only one", "Any number", "Two at most", "One per interface"),
        q(15, "OOP", "medium",
            "Can an interface have default methods?",
            "Since Java 8, interfaces can have default and static methods that include an implementation.",
            "Yes, since Java 8", "No, never", "Yes, since Java 5", "Only static methods"),
        q(16, "OOP", "medium",
            "When is method overloading resolved?",
            "The compiler picks the overload based on the argument types, so overloading is resolved at compile time.",
            "Compile time", "Runtime", "Class loading time", "Garbage collection time"),
        q(17, "OOP", "hard",
            "When is method overriding resolved?",
            "Overriding uses dynamic dispatch: the JVM calls the method of the object's actual class at runtime.",
            "Runtime", "Compile time", "Never, it is static", "At class loading"),
        q(18, "OOP", "hard",
            "What does the record keyword (Java 16+) create?",
            "A record is a concise immutable data carrier. It generates the constructor, getters, equals, hashCode and toString.",
            "A concise immutable data class", "A mutable JavaBean", "An abstract base class", "A type of enum"),

        /* ---------------- Collections ---------------- */
        q(19, "Collections", "easy",
            "Which collection does not allow duplicate elements?",
            "A Set stores unique elements. HashSet is the most common implementation.",
            "HashSet", "ArrayList", "LinkedList", "Vector"),
        q(20, "Collections", "medium",
            "Which Map keeps keys in insertion order?",
            "LinkedHashMap maintains insertion order. HashMap makes no ordering guarantee.",
            "LinkedHashMap", "HashMap", "TreeMap", "Hashtable"),
        q(21, "Collections", "medium",
            "Which Map keeps its keys sorted?",
            "TreeMap stores entries in sorted key order, using natural ordering or a Comparator.",
            "TreeMap", "HashMap", "LinkedHashMap", "ConcurrentHashMap"),
        q(22, "Collections", "medium",
            "What is the time complexity of get(i) on an ArrayList?",
            "ArrayList is backed by an array, so indexed access takes constant time.",
            "O(1)", "O(n)", "O(log n)", "O(n^2)"),
        q(23, "Collections", "hard",
            "Which of these does NOT extend the Collection interface?",
            "Map has its own hierarchy and does not extend Collection. List, Set and Queue all do.",
            "Map", "List", "Set", "Queue"),
        q(24, "Collections", "hard",
            "Which map is designed for safe concurrent access by many threads?",
            "ConcurrentHashMap allows concurrent reads and safe updates without locking the whole map.",
            "ConcurrentHashMap", "HashMap", "ArrayList", "LinkedList"),
        q(25, "Collections", "hard",
            "What happens if you call list.remove(x) inside a for-each loop over that same list?",
            "The iterator detects the structural change and throws ConcurrentModificationException. Use Iterator.remove() or removeIf() instead.",
            "ConcurrentModificationException is thrown", "The element is removed safely",
            "NullPointerException is thrown", "IndexOutOfBoundsException is thrown"),

        /* ---------------- Exceptions ---------------- */
        q(26, "Exceptions", "easy",
            "Which of these is a checked exception?",
            "Checked exceptions such as IOException must be caught or declared. Unchecked exceptions extend RuntimeException.",
            "IOException", "NullPointerException", "ArithmeticException", "IllegalArgumentException"),
        q(27, "Exceptions", "easy",
            "Which block always runs, whether or not an exception occurs?",
            "finally runs after try and catch, even when an exception is thrown or a return statement executes.",
            "finally", "catch", "throws", "final"),
        q(28, "Exceptions", "medium",
            "Which of these is an Error rather than an Exception?",
            "Errors such as OutOfMemoryError signal serious problems that applications normally should not catch.",
            "OutOfMemoryError", "NullPointerException", "IOException", "IllegalStateException"),
        q(29, "Exceptions", "medium",
            "Which interface must a resource implement to be used in try-with-resources?",
            "try-with-resources requires AutoCloseable, which defines the close() method.",
            "AutoCloseable", "Serializable", "Runnable", "Cloneable"),
        q(30, "Exceptions", "hard",
            "Which keyword actually throws an exception object?",
            "throw creates the exception. throws in a method signature declares that the method may throw it.",
            "throw", "throws", "raise", "catch"),

        /* ---------------- Java 8+ ---------------- */
        q(31, "Java 8+", "easy",
            "Which is a valid Java lambda expression?",
            "Java lambdas use the arrow -> syntax, not =>.",
            "(a, b) -> a + b", "(a, b) => a + b", "function(a, b) { return a + b; }", "lambda a, b: a + b"),
        q(32, "Java 8+", "medium",
            "Which functional interface takes one argument and returns a boolean?",
            "Predicate has test(T), which returns boolean. It is often used with filter().",
            "Predicate", "Function", "Supplier", "Consumer"),
        q(33, "Java 8+", "medium",
            "Which stream operation is a terminal operation?",
            "Terminal operations such as count(), collect() or forEach() produce a result and end the pipeline.",
            "count()", "filter()", "map()", "sorted()"),
        q(34, "Java 8+", "hard",
            "What does Optional.empty() return?",
            "It returns an Optional that holds no value. Calling get() on it throws NoSuchElementException.",
            "An Optional with no value", "null", "An empty String", "An Optional holding 0"),

        /* ---------------- Concurrency ---------------- */
        q(35, "Concurrency", "medium",
            "Which keyword ensures only one thread runs a block of code at a time?",
            "synchronized provides mutual exclusion using the object's monitor lock.",
            "synchronized", "volatile", "transient", "static"),
        q(36, "Concurrency", "medium",
            "Which method starts a new thread of execution?",
            "start() creates a new thread that then runs the code in run(). Calling run() directly runs it in the current thread.",
            "start()", "run()", "call()", "execute()"),
        q(37, "Concurrency", "hard",
            "Which interface represents a task that returns a value and may throw a checked exception?",
            "Callable<V> has call(), which returns V. Runnable.run() returns nothing.",
            "Callable", "Runnable", "Thread", "Future"),
        q(38, "Concurrency", "hard",
            "What does the volatile keyword guarantee?",
            "volatile makes writes visible to other threads. It does not make compound actions such as count++ atomic.",
            "Visibility of changes across threads", "Atomic compound operations", "Mutual exclusion", "Faster thread creation"),

        /* ---------------- Spring Boot ---------------- */
        q(39, "Spring Boot", "easy",
            "Which annotation marks the entry point of a Spring Boot application?",
            "@SpringBootApplication combines auto-configuration, component scanning and configuration.",
            "@SpringBootApplication", "@Component", "@Bean", "@Service"),
        q(40, "Spring Boot", "medium",
            "What does @RestController combine?",
            "@RestController is @Controller plus @ResponseBody, so each method's return value is written directly to the response body.",
            "@Controller and @ResponseBody", "@Service and @Repository", "@Component and @Bean", "@Controller and @RequestMapping"),
        q(41, "Spring Boot", "medium",
            "Which annotation asks Spring to inject a dependency into a bean?",
            "@Autowired tells Spring to inject a matching bean, usually through the constructor.",
            "@Autowired", "@Entity", "@Table", "@Id"),
        q(42, "Spring Boot", "medium",
            "Which embedded server does Spring Boot use by default for web apps?",
            "spring-boot-starter-web includes Tomcat by default. Jetty and Undertow can be used instead.",
            "Tomcat", "Jetty", "Netty", "Undertow"),

        /* ---------------- Web Development ---------------- */
        q(43, "Web Development", "easy",
            "Which HTML tag creates the largest heading?",
            "<h1> is the top-level heading and <h6> is the smallest.",
            "<h1>", "<h6>", "<heading>", "<head>"),
        q(44, "Web Development", "easy",
            "Which CSS property sets the text colour?",
            "The color property controls the colour of text.",
            "color", "font-color", "text-color", "foreground"),
        q(45, "Web Development", "medium",
            "What does the === operator check in JavaScript?",
            "Strict equality compares both value and type, without type coercion.",
            "Value and type, without coercion", "Value only, with type coercion", "Reference equality only", "Type only"),
        q(46, "Web Development", "easy",
            "Which HTTP method is typically used to create a new resource?",
            "POST is conventionally used to create a resource on the server.",
            "POST", "GET", "PUT", "DELETE")
    );

    /* =====================================================================
     *  SERVICE
     * ===================================================================== */

    @Service
    public static class QuizService {

        public List<String> categories() {
            return QUESTIONS.stream().map(Question::category).distinct().toList();
        }

        public List<QuestionView> getQuestions(String category, int count) {
            boolean allTopics = category == null || category.isBlank() || category.equalsIgnoreCase("all");
            List<Question> pool = new ArrayList<>(QUESTIONS.stream()
                    .filter(q -> allTopics || q.category().equalsIgnoreCase(category))
                    .toList());
            Collections.shuffle(pool);
            return pool.stream()
                    .limit(Math.max(1, count))
                    .map(q -> new QuestionView(q.id(), q.category(), q.difficulty(), q.text(), q.options()))
                    .toList();
        }

        public CheckResponse check(CheckRequest req) {
            Question q = QUESTIONS.stream()
                    .filter(x -> x.id().equals(req.questionId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Unknown question id: " + req.questionId()));
            return new CheckResponse(req.selectedIndex() == q.answerIndex(), q.answerIndex(), q.explanation());
        }
    }

    /* =====================================================================
     *  CONTROLLERS
     * ===================================================================== */

    @RestController
    @RequestMapping("/api")
    public static class QuizController {

        private final QuizService quizService;

        public QuizController(QuizService quizService) {
            this.quizService = quizService;
        }

        @GetMapping("/categories")
        public List<String> categories() {
            return quizService.categories();
        }

        @GetMapping("/questions")
        public List<QuestionView> questions(@RequestParam(required = false) String category,
                                            @RequestParam(defaultValue = "10") int count) {
            return quizService.getQuestions(category, Math.min(count, 50));
        }

        @PostMapping("/check")
        public CheckResponse check(@RequestBody CheckRequest request) {
            return quizService.check(request);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @RestController
    public static class PageController {

        @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
        public String index() {
            return PAGE;
        }
    }

    /* =====================================================================
     *  FRONTEND (served from "/")
     * ===================================================================== */

    static final String PAGE = """
<!DOCTYPE html>
<html lang="en" data-theme="light">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>JavaQuiz</title>
  <script>
    (function () {
      var saved = null;
      try { saved = localStorage.getItem('jq-theme'); } catch (e) {}
      var dark = saved ? saved === 'dark' : window.matchMedia('(prefers-color-scheme: dark)').matches;
      document.documentElement.dataset.theme = dark ? 'dark' : 'light';
    })();
  </script>
  <style>
    :root {
      --bg: #fafafa; --surface: #ffffff; --text: #111827; --muted: #6b7280; --subtle: #9ca3af;
      --border: #e5e7eb; --border-strong: #d1d5db; --hover: #f3f4f6;
      --accent: #2563eb; --accent-soft: #eff6ff; --accent-text: #ffffff;
      --ok: #15803d; --ok-soft: #f0fdf4; --ok-border: #86efac;
      --bad: #b91c1c; --bad-soft: #fef2f2; --bad-border: #fca5a5;
    }
    [data-theme="dark"] {
      --bg: #0b0d12; --surface: #12151c; --text: #e5e7eb; --muted: #9ca3af; --subtle: #6b7280;
      --border: #242935; --border-strong: #353b4a; --hover: #1a1e27;
      --accent: #3b82f6; --accent-soft: #111d33; --accent-text: #ffffff;
      --ok: #4ade80; --ok-soft: #0f1f16; --ok-border: #166534;
      --bad: #f87171; --bad-soft: #2a1414; --bad-border: #7f1d1d;
    }
    @media (prefers-color-scheme: dark) {
      :root:not([data-theme="light"]) {
        --bg: #0b0d12; --surface: #12151c; --text: #e5e7eb; --muted: #9ca3af; --subtle: #6b7280;
        --border: #242935; --border-strong: #353b4a; --hover: #1a1e27;
        --accent: #3b82f6; --accent-soft: #111d33; --accent-text: #ffffff;
        --ok: #4ade80; --ok-soft: #0f1f16; --ok-border: #166534;
        --bad: #f87171; --bad-soft: #2a1414; --bad-border: #7f1d1d;
      }
    }

    * { box-sizing: border-box; }
    [hidden] { display: none !important; }
    html { -webkit-text-size-adjust: 100%; }
    body {
      margin: 0; min-height: 100vh; background: var(--bg); color: var(--text);
      font-family: Inter, system-ui, -apple-system, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
      font-size: 15px; line-height: 1.55; -webkit-font-smoothing: antialiased;
    }
    button { font: inherit; color: inherit; }
    :focus-visible { outline: 2px solid var(--accent); outline-offset: 2px; border-radius: 6px; }

    /* Header */
    .header {
      position: sticky; top: 0; z-index: 5; background: var(--bg);
      border-bottom: 1px solid var(--border);
    }
    .header-inner {
      max-width: 680px; margin: 0 auto; height: 56px; padding: 0 20px;
      display: flex; align-items: center; justify-content: space-between;
    }
    .brand { display: flex; align-items: center; gap: 10px; font-weight: 600; letter-spacing: -0.01em; }
    .mark {
      width: 26px; height: 26px; border-radius: 7px; background: var(--text); color: var(--bg);
      display: grid; place-items: center; font-size: 13px; font-weight: 700;
    }
    .icon-btn {
      width: 34px; height: 34px; display: grid; place-items: center; border-radius: 8px;
      background: transparent; border: 1px solid transparent; cursor: pointer; color: var(--muted);
    }
    .icon-btn:hover { background: var(--hover); color: var(--text); }
    .icon-btn svg { width: 18px; height: 18px; }
    .theme-icon-dark { display: none; }
    [data-theme="dark"] .theme-icon-light { display: none; }
    [data-theme="dark"] .theme-icon-dark { display: block; }
    @media (prefers-color-scheme: dark) {
      :root:not([data-theme="light"]) .theme-icon-light { display: none; }
      :root:not([data-theme="light"]) .theme-icon-dark { display: block; }
    }

    /* Layout */
    .page { max-width: 680px; margin: 0 auto; padding: 40px 20px 64px; }
    .screen { animation: fade 0.25s ease; }
    @keyframes fade { from { opacity: 0; } to { opacity: 1; } }

    .eyebrow { font-size: 12px; font-weight: 600; letter-spacing: 0.06em; text-transform: uppercase; color: var(--muted); margin: 0 0 8px; }
    h1 { font-size: 28px; font-weight: 650; letter-spacing: -0.02em; line-height: 1.2; margin: 0 0 8px; }
    .lead { color: var(--muted); margin: 0 0 32px; }
    .label { font-size: 13px; font-weight: 600; color: var(--muted); margin: 28px 0 10px; }

    /* Chips (segmented options) */
    .options-row { display: flex; flex-wrap: wrap; gap: 8px; }
    .chip {
      background: var(--surface); border: 1px solid var(--border-strong); border-radius: 8px;
      padding: 8px 14px; font-size: 14px; cursor: pointer; transition: background 0.15s, border-color 0.15s;
    }
    .chip:hover { background: var(--hover); }
    .chip[aria-pressed="true"] { background: var(--accent-soft); border-color: var(--accent); color: var(--accent); font-weight: 600; }

    /* Buttons */
    .btn {
      display: inline-flex; align-items: center; justify-content: center; gap: 8px;
      height: 42px; padding: 0 18px; border-radius: 8px; border: 1px solid transparent;
      font-size: 14px; font-weight: 600; cursor: pointer; transition: background 0.15s, opacity 0.15s;
    }
    .btn-primary { background: var(--text); color: var(--bg); }
    .btn-primary:hover { opacity: 0.88; }
    .btn-secondary { background: var(--surface); border-color: var(--border-strong); color: var(--text); }
    .btn-secondary:hover { background: var(--hover); }
    .btn-text { background: transparent; color: var(--muted); padding: 0 8px; height: 34px; }
    .btn-text:hover { color: var(--text); }
    .btn:disabled { opacity: 0.5; cursor: not-allowed; }
    .btn-block { width: 100%; height: 46px; margin-top: 36px; font-size: 15px; }

    /* Start screen */
    .stats {
      display: grid; grid-template-columns: repeat(3, 1fr); margin-top: 36px;
      border: 1px solid var(--border); border-radius: 12px; background: var(--surface);
    }
    .stat { padding: 16px 18px; }
    .stat + .stat { border-left: 1px solid var(--border); }
    .stat-value { font-size: 20px; font-weight: 650; font-variant-numeric: tabular-nums; }
    .stat-label { font-size: 12px; color: var(--muted); }

    /* Quiz screen */
    .quiz-bar { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
    .counter { font-size: 14px; color: var(--muted); font-variant-numeric: tabular-nums; }
    .timer { font-size: 14px; font-weight: 600; font-variant-numeric: tabular-nums; color: var(--text); }
    .timer.urgent { color: var(--bad); }
    .track { height: 3px; background: var(--border); border-radius: 99px; overflow: hidden; margin-top: 14px; }
    .track > div { height: 100%; width: 0; background: var(--text); transition: width 0.4s ease; }
    .timer-track { height: 2px; background: var(--border); border-radius: 99px; overflow: hidden; margin-top: 6px; }
    #timer-bar { height: 100%; width: 100%; background: var(--muted); transition: width 0.9s linear, background 0.3s; }
    #timer-bar.urgent { background: var(--bad); }

    .meta { display: flex; gap: 14px; margin-top: 36px; font-size: 13px; color: var(--muted); }
    .meta .difficulty { text-transform: capitalize; }
    .question { font-size: 22px; font-weight: 600; letter-spacing: -0.015em; line-height: 1.35; margin: 10px 0 24px; outline: none; }

    .options { display: grid; gap: 8px; }
    .option {
      display: flex; align-items: center; gap: 14px; width: 100%; text-align: left;
      background: var(--surface); border: 1px solid var(--border); border-radius: 10px;
      padding: 13px 14px; font-size: 15px; cursor: pointer; transition: border-color 0.15s, background 0.15s;
    }
    .option:hover:not(:disabled) { border-color: var(--border-strong); background: var(--hover); }
    .option:disabled { cursor: default; }
    .letter {
      flex: none; width: 26px; height: 26px; display: grid; place-items: center; border-radius: 6px;
      border: 1px solid var(--border-strong); color: var(--muted); font-size: 12px; font-weight: 600;
    }
    .option.correct { border-color: var(--ok-border); background: var(--ok-soft); }
    .option.correct .letter { background: var(--ok); border-color: var(--ok); color: #fff; }
    .option.wrong { border-color: var(--bad-border); background: var(--bad-soft); }
    .option.wrong .letter { background: var(--bad); border-color: var(--bad); color: #fff; }
    .option.dim { opacity: 0.55; }

    .feedback { margin-top: 20px; padding: 14px 16px; border-radius: 10px; border: 1px solid var(--border); }
    .feedback.good { background: var(--ok-soft); border-color: var(--ok-border); }
    .feedback.bad { background: var(--bad-soft); border-color: var(--bad-border); }
    .feedback-title { font-weight: 600; margin: 0; }
    .feedback.good .feedback-title { color: var(--ok); }
    .feedback.bad .feedback-title { color: var(--bad); }
    .feedback-text { margin: 4px 0 0; color: var(--muted); font-size: 14px; }

    .footer-row { display: flex; align-items: center; justify-content: space-between; margin-top: 28px; gap: 12px; }
    .kbd-hint { font-size: 12px; color: var(--subtle); }
    kbd {
      font-family: inherit; font-size: 11px; border: 1px solid var(--border-strong); border-bottom-width: 2px;
      border-radius: 4px; padding: 0 5px; color: var(--muted); background: var(--surface);
    }

    /* Result screen */
    .summary { display: flex; align-items: flex-end; justify-content: space-between; gap: 24px; flex-wrap: wrap;
      padding: 28px; border: 1px solid var(--border); border-radius: 12px; background: var(--surface); }
    .big { font-size: 56px; font-weight: 650; letter-spacing: -0.03em; line-height: 1; font-variant-numeric: tabular-nums; }
    .big small { font-size: 22px; color: var(--muted); font-weight: 500; }
    .summary-text { text-align: right; }
    .summary-text .pct { font-size: 24px; font-weight: 650; }
    .summary-text p { margin: 4px 0 0; color: var(--muted); font-size: 14px; }

    .section-title { font-size: 13px; font-weight: 600; color: var(--muted); margin: 32px 0 12px; }
    .topic-row { display: grid; grid-template-columns: 150px 1fr 56px; align-items: center; gap: 14px; padding: 8px 0; font-size: 14px; }
    .topic-bar { height: 6px; background: var(--border); border-radius: 99px; overflow: hidden; }
    .topic-bar > div { height: 100%; background: var(--text); }
    .topic-score { text-align: right; color: var(--muted); font-variant-numeric: tabular-nums; }

    .review { list-style: none; margin: 0; padding: 0; border: 1px solid var(--border); border-radius: 12px; background: var(--surface); overflow: hidden; }
    .review li { display: flex; gap: 12px; padding: 14px 16px; border-top: 1px solid var(--border); }
    .review li:first-child { border-top: 0; }
    .mark-ok, .mark-no {
      flex: none; width: 20px; height: 20px; border-radius: 50%; display: grid; place-items: center; margin-top: 2px;
      font-size: 12px; font-weight: 700;
    }
    .mark-ok { background: var(--ok-soft); color: var(--ok); }
    .mark-no { background: var(--bad-soft); color: var(--bad); }
    .review-body { min-width: 0; }
    .review-q { font-weight: 550; margin: 0 0 4px; }
    .review-a { font-size: 14px; margin: 0; color: var(--muted); }
    .review-a b { color: var(--text); font-weight: 550; }
    .review-x { font-size: 13px; color: var(--muted); margin: 6px 0 0; }

    .result-actions { display: flex; gap: 10px; margin-top: 28px; flex-wrap: wrap; }

    /* Toast */
    .toast {
      position: fixed; left: 50%; bottom: 24px; transform: translate(-50%, 120px);
      max-width: calc(100vw - 32px); padding: 10px 16px; border-radius: 8px;
      background: var(--text); color: var(--bg); font-size: 14px; transition: transform 0.25s ease;
    }
    .toast.show { transform: translate(-50%, 0); }

    @media (max-width: 560px) {
      .page { padding: 28px 16px 48px; }
      h1 { font-size: 24px; }
      .question { font-size: 19px; }
      .stat { padding: 14px 12px; }
      .stat-value { font-size: 17px; }
      .topic-row { grid-template-columns: 110px 1fr 48px; }
      .kbd-hint { display: none; }
      .footer-row .btn { width: 100%; }
      .footer-row { flex-direction: column-reverse; align-items: stretch; }
      .big { font-size: 44px; }
      .summary-text { text-align: left; }
    }
    @media (prefers-reduced-motion: reduce) {
      *, *::before, *::after { animation: none !important; transition: none !important; }
    }
  </style>
</head>
<body>
  <header class="header">
    <div class="header-inner">
      <div class="brand"><span class="mark" aria-hidden="true">J</span><span>JavaQuiz</span></div>
      <button id="theme-toggle" class="icon-btn" type="button" aria-label="Toggle dark mode">
        <svg class="theme-icon-light" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8z"/></svg>
        <svg class="theme-icon-dark" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4"/></svg>
      </button>
    </div>
  </header>

  <main class="page">

    <section id="start-screen" class="screen">
      <p class="eyebrow">Practice quiz</p>
      <h1>Test your Java knowledge</h1>
      <p class="lead">Choose a topic and the number of questions. You get 20 seconds per question.</p>

      <div class="label">Topic</div>
      <div id="category-list" class="options-row" role="group" aria-label="Topic">
        <button class="chip" type="button" data-value="all" aria-pressed="true">All topics</button>
      </div>

      <div class="label">Number of questions</div>
      <div id="count-list" class="options-row" role="group" aria-label="Number of questions">
        <button class="chip" type="button" data-value="5" aria-pressed="false">5</button>
        <button class="chip" type="button" data-value="10" aria-pressed="true">10</button>
        <button class="chip" type="button" data-value="15" aria-pressed="false">15</button>
        <button class="chip" type="button" data-value="20" aria-pressed="false">20</button>
      </div>

      <button id="start-btn" class="btn btn-primary btn-block" type="button">Start quiz</button>

      <div class="stats">
        <div class="stat"><div id="stat-best" class="stat-value">-</div><div class="stat-label">Best score</div></div>
        <div class="stat"><div id="stat-attempts" class="stat-value">0</div><div class="stat-label">Attempts</div></div>
        <div class="stat"><div id="stat-last" class="stat-value">-</div><div class="stat-label">Last score</div></div>
      </div>
    </section>

    <section id="quiz-screen" class="screen" hidden>
      <div class="quiz-bar">
        <button id="quit-btn" class="btn btn-text" type="button">Exit</button>
        <span id="counter" class="counter"></span>
        <span id="timer" class="timer">0:20</span>
      </div>
      <div class="track" role="progressbar" aria-label="Quiz progress"><div id="progress-fill"></div></div>
      <div class="timer-track"><div id="timer-bar"></div></div>

      <div class="meta">
        <span id="q-category"></span>
        <span id="q-difficulty" class="difficulty"></span>
      </div>

      <h2 id="q-text" class="question" tabindex="-1"></h2>
      <div id="options" class="options"></div>

      <div id="feedback" class="feedback" role="status" hidden>
        <p id="feedback-title" class="feedback-title"></p>
        <p id="feedback-text" class="feedback-text"></p>
      </div>

      <div class="footer-row">
        <span class="kbd-hint">Press <kbd>1</kbd>-<kbd>4</kbd> to answer, <kbd>Enter</kbd> to continue</span>
        <button id="next-btn" class="btn btn-primary" type="button" hidden>Next question</button>
      </div>
    </section>

    <section id="result-screen" class="screen" hidden>
      <div class="summary">
        <div>
          <p class="eyebrow">Your score</p>
          <div class="big"><span id="result-score"></span></div>
        </div>
        <div class="summary-text">
          <div id="result-pct" class="pct"></div>
          <h2 id="result-title" style="font-size:18px;margin:6px 0 0;font-weight:600"></h2>
          <p id="result-sub"></p>
        </div>
      </div>

      <div class="section-title">By topic</div>
      <div id="breakdown"></div>

      <div class="section-title">Review</div>
      <ol id="review" class="review"></ol>

      <div class="result-actions">
        <button id="retry-btn" class="btn btn-primary" type="button">Try again</button>
        <button id="home-btn" class="btn btn-secondary" type="button">Change settings</button>
      </div>
    </section>
  </main>

  <div id="toast" class="toast" role="status" aria-live="polite"></div>

  <script>
  (() => {
    'use strict';

    const API = '/api';
    const TIME_LIMIT = 20;
    const LETTERS = ['A', 'B', 'C', 'D', 'E'];
    const KEY_BEST = 'jq-best', KEY_ATTEMPTS = 'jq-attempts', KEY_LAST = 'jq-last', KEY_THEME = 'jq-theme';

    const $ = (sel) => document.querySelector(sel);
    const screens = { start: $('#start-screen'), quiz: $('#quiz-screen'), result: $('#result-screen') };

    const state = {
      category: 'all', count: 10, questions: [], index: 0, score: 0,
      answers: [], locked: false, timeLeft: TIME_LIMIT, timer: null,
    };

    const store = {
      get(key, fallback) {
        try { const v = localStorage.getItem(key); return v === null ? fallback : JSON.parse(v); }
        catch (e) { return fallback; }
      },
      set(key, value) {
        try { localStorage.setItem(key, JSON.stringify(value)); } catch (e) {}
      },
    };

    function show(name) {
      Object.entries(screens).forEach(([key, el]) => { el.hidden = key !== name; });
      window.scrollTo({ top: 0 });
    }

    async function api(path, options = {}) {
      const res = await fetch(API + path, { headers: { 'Content-Type': 'application/json' }, ...options });
      const data = await res.json().catch(() => ({}));
      if (!res.ok) throw new Error(data.error || `Request failed (${res.status})`);
      return data;
    }

    let toastTimer;
    function toast(message) {
      const el = $('#toast');
      el.textContent = message;
      el.classList.add('show');
      clearTimeout(toastTimer);
      toastTimer = setTimeout(() => el.classList.remove('show'), 3000);
    }

    function loadStats() {
      const best = store.get(KEY_BEST, null);
      const attempts = store.get(KEY_ATTEMPTS, 0);
      const last = store.get(KEY_LAST, null);
      $('#stat-best').textContent = best === null ? '-' : `${best}%`;
      $('#stat-attempts').textContent = attempts;
      $('#stat-last').textContent = last === null ? '-' : `${last}%`;
    }

    async function loadCategories() {
      try {
        const categories = await api('/categories');
        const group = $('#category-list');
        categories.forEach((name) => {
          const chip = document.createElement('button');
          chip.className = 'chip';
          chip.type = 'button';
          chip.dataset.value = name;
          chip.textContent = name;
          chip.setAttribute('aria-pressed', 'false');
          group.appendChild(chip);
        });
      } catch (err) {
        toast('Could not reach the server. Is the app running?');
      }
    }

    function bindChipGroup(group, onSelect) {
      group.addEventListener('click', (e) => {
        const chip = e.target.closest('.chip');
        if (!chip) return;
        group.querySelectorAll('.chip').forEach((c) => {
          const active = c === chip;
          c.setAttribute('aria-pressed', String(active));
        });
        onSelect(chip.dataset.value);
      });
    }

    async function startQuiz() {
      const btn = $('#start-btn');
      btn.disabled = true;
      btn.textContent = 'Loading...';
      try {
        const params = new URLSearchParams({ category: state.category, count: state.count });
        state.questions = await api(`/questions?${params}`);
        if (!state.questions.length) throw new Error('No questions available for this topic yet.');
        Object.assign(state, { index: 0, score: 0, answers: [] });
        show('quiz');
        renderQuestion();
      } catch (err) {
        toast(err.message);
      } finally {
        btn.disabled = false;
        btn.textContent = 'Start quiz';
      }
    }

    function renderQuestion() {
      const q = state.questions[state.index];
      const total = state.questions.length;

      state.locked = false;
      $('#progress-fill').style.width = `${(state.index / total) * 100}%`;
      $('#counter').textContent = `Question ${state.index + 1} of ${total}`;
      $('#q-category').textContent = q.category;
      $('#q-difficulty').textContent = q.difficulty;
      $('#q-text').textContent = q.text;

      const list = $('#options');
      list.innerHTML = '';
      q.options.forEach((text, i) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'option';
        btn.dataset.index = i;
        btn.setAttribute('aria-label', `Option ${LETTERS[i]}: ${text}`);

        const letter = document.createElement('span');
        letter.className = 'letter';
        letter.textContent = LETTERS[i];

        const label = document.createElement('span');
        label.textContent = text;

        btn.append(letter, label);
        list.appendChild(btn);
      });

      $('#feedback').hidden = true;
      $('#next-btn').hidden = true;
      $('#q-text').focus({ preventScroll: true });
      startTimer();
    }

    function startTimer() {
      clearInterval(state.timer);
      state.timeLeft = TIME_LIMIT;
      updateTimer();
      state.timer = setInterval(() => {
        state.timeLeft -= 1;
        updateTimer();
        if (state.timeLeft <= 0) {
          clearInterval(state.timer);
          submitAnswer(-1);
        }
      }, 1000);
    }

    function updateTimer() {
      const timer = $('#timer');
      const bar = $('#timer-bar');
      const urgent = state.timeLeft <= 5;
      timer.textContent = `0:${String(Math.max(state.timeLeft, 0)).padStart(2, '0')}`;
      timer.classList.toggle('urgent', urgent);
      bar.classList.toggle('urgent', urgent);
      bar.style.width = `${(Math.max(state.timeLeft, 0) / TIME_LIMIT) * 100}%`;
    }

    async function submitAnswer(selectedIndex) {
      if (state.locked) return;
      state.locked = true;
      clearInterval(state.timer);

      const q = state.questions[state.index];
      let res;
      try {
        res = await api('/check', {
          method: 'POST',
          body: JSON.stringify({ questionId: q.id, selectedIndex }),
        });
      } catch (err) {
        toast(err.message);
        state.locked = false;
        startTimer();
        return;
      }

      if (res.correct) state.score += 1;
      state.answers.push({
        question: q, selected: selectedIndex, correctIndex: res.correctIndex,
        correct: res.correct, explanation: res.explanation,
      });

      highlightOptions(selectedIndex, res.correctIndex);
      showFeedback(res, selectedIndex);

      const next = $('#next-btn');
      next.textContent = state.index === state.questions.length - 1 ? 'See results' : 'Next question';
      next.hidden = false;
      next.focus({ preventScroll: true });
    }

    function highlightOptions(selected, correctIndex) {
      document.querySelectorAll('.option').forEach((btn) => {
        const i = Number(btn.dataset.index);
        btn.disabled = true;
        if (i === correctIndex) btn.classList.add('correct');
        else if (i === selected) btn.classList.add('wrong');
        else btn.classList.add('dim');
      });
    }

    function showFeedback(res, selected) {
      const box = $('#feedback');
      box.className = `feedback ${res.correct ? 'good' : 'bad'}`;
      $('#feedback-title').textContent = res.correct
        ? 'Correct'
        : (selected < 0 ? "Time's up" : 'Incorrect');
      $('#feedback-text').textContent = res.explanation;
      box.hidden = false;
    }

    function nextQuestion() {
      state.index += 1;
      if (state.index >= state.questions.length) showResults();
      else renderQuestion();
    }

    function showResults() {
      show('result');
      const total = state.questions.length;
      const pct = Math.round((state.score / total) * 100);

      $('#result-score').innerHTML = `${state.score}<small> / ${total}</small>`;
      $('#result-pct').textContent = `${pct}% correct`;
      $('#result-title').textContent = pct >= 80 ? 'Excellent work' : pct >= 50 ? 'Good effort' : 'Keep practising';
      $('#result-sub').textContent = `You answered ${state.score} of ${total} questions correctly.`;

      saveStats(pct);
      renderBreakdown();
      renderReview();
    }

    function saveStats(pct) {
      const best = store.get(KEY_BEST, null);
      if (best === null || pct > best) store.set(KEY_BEST, pct);
      store.set(KEY_ATTEMPTS, store.get(KEY_ATTEMPTS, 0) + 1);
      store.set(KEY_LAST, pct);
      loadStats();
    }

    function renderBreakdown() {
      const groups = {};
      state.answers.forEach((a) => {
        const name = a.question.category;
        if (!groups[name]) groups[name] = { total: 0, correct: 0 };
        groups[name].total += 1;
        if (a.correct) groups[name].correct += 1;
      });

      const box = $('#breakdown');
      box.innerHTML = '';
      Object.entries(groups).forEach(([name, g]) => {
        const row = document.createElement('div');
        row.className = 'topic-row';

        const label = document.createElement('span');
        label.textContent = name;

        const track = document.createElement('div');
        track.className = 'topic-bar';
        const fill = document.createElement('div');
        fill.style.width = `${(g.correct / g.total) * 100}%`;
        track.appendChild(fill);

        const score = document.createElement('span');
        score.className = 'topic-score';
        score.textContent = `${g.correct}/${g.total}`;

        row.append(label, track, score);
        box.appendChild(row);
      });
    }

    function renderReview() {
      const review = $('#review');
      review.innerHTML = '';
      state.answers.forEach((a, n) => {
        const li = document.createElement('li');

        const mark = document.createElement('span');
        mark.className = a.correct ? 'mark-ok' : 'mark-no';
        mark.textContent = a.correct ? '✓' : '✕';
        mark.setAttribute('aria-hidden', 'true');

        const body = document.createElement('div');
        body.className = 'review-body';

        const title = document.createElement('p');
        title.className = 'review-q';
        title.textContent = `${n + 1}. ${a.question.text}`;

        const detail = document.createElement('p');
        detail.className = 'review-a';
        const correctText = a.question.options[a.correctIndex];
        if (a.correct) {
          detail.textContent = `Answer: ${correctText}`;
        } else {
          const yours = a.selected < 0 ? 'No answer' : a.question.options[a.selected];
          detail.append('Your answer: ', yours, ' · Correct: ');
          const b = document.createElement('b');
          b.textContent = correctText;
          detail.appendChild(b);
        }

        const explain = document.createElement('p');
        explain.className = 'review-x';
        explain.textContent = a.explanation;

        body.append(title, detail, explain);
        li.append(mark, body);
        review.appendChild(li);
      });
    }

    function toggleTheme() {
      const current = document.documentElement.dataset.theme;
      const next = current === 'dark' ? 'light' : 'dark';
      document.documentElement.dataset.theme = next;
      store.set(KEY_THEME, next);
    }

    bindChipGroup($('#category-list'), (value) => { state.category = value; });
    bindChipGroup($('#count-list'), (value) => { state.count = Number(value); });

    $('#start-btn').addEventListener('click', startQuiz);
    $('#next-btn').addEventListener('click', nextQuestion);
    $('#retry-btn').addEventListener('click', startQuiz);
    $('#home-btn').addEventListener('click', () => { loadStats(); show('start'); });
    $('#theme-toggle').addEventListener('click', toggleTheme);

    $('#quit-btn').addEventListener('click', () => {
      if (!confirm('Leave this quiz? Your progress will be lost.')) return;
      clearInterval(state.timer);
      loadStats();
      show('start');
    });

    $('#options').addEventListener('click', (e) => {
      const btn = e.target.closest('.option');
      if (btn && !state.locked) submitAnswer(Number(btn.dataset.index));
    });

    document.addEventListener('keydown', (e) => {
      if (screens.quiz.hidden) return;
      const key = e.key.toUpperCase();
      const letterIndex = LETTERS.indexOf(key);
      const numberIndex = /^[1-4]$/.test(e.key) ? Number(e.key) - 1 : -1;
      const idx = numberIndex >= 0 ? numberIndex : letterIndex;

      if (idx >= 0 && !state.locked && idx < state.questions[state.index].options.length) {
        submitAnswer(idx);
      }
      if (e.key === 'Enter' && !$('#next-btn').hidden && e.target.tagName !== 'BUTTON') {
        nextQuestion();
      }
    });

    loadStats();
    loadCategories();
  })();
  </script>
</body>
</html>
""";
}