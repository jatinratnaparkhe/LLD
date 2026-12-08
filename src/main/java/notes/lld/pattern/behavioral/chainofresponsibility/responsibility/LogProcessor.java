package notes.lld.pattern.behavioral.chainofresponsibility.responsibility;

public abstract class LogProcessor {
    public final static int ERROR = 1;
    public final static int DEBUG = 2;
    public final static int INFO = 3;

    private final LogProcessor nextLogProcessor;

    public LogProcessor(LogProcessor logProcessor) {
        this.nextLogProcessor = logProcessor;
    }

    public void log(int logLevel, String message) {
        if(nextLogProcessor != null) {
            nextLogProcessor.log(logLevel, message);
        }
    }
}
