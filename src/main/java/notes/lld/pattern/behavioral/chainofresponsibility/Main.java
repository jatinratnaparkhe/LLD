package notes.lld.pattern.behavioral.chainofresponsibility;

import notes.lld.pattern.behavioral.chainofresponsibility.responsibility.DebugLogProcessor;
import notes.lld.pattern.behavioral.chainofresponsibility.responsibility.ErrorLogProcessor;
import notes.lld.pattern.behavioral.chainofresponsibility.responsibility.InfoLogProcessor;
import notes.lld.pattern.behavioral.chainofresponsibility.responsibility.LogProcessor;

public class Main {
    public static void main(String[] args) {
        LogProcessor logproc = new InfoLogProcessor(new DebugLogProcessor(new ErrorLogProcessor(null)));
        logproc.log(LogProcessor.ERROR, "NullPointerException");
        logproc.log(LogProcessor.DEBUG, "Prepared SQL Statement : select * from dual");
        logproc.log(LogProcessor.INFO, "LogProcessor implemented successfully");
    }
}
