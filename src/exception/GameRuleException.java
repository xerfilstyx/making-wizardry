package exception;

public class GameRuleException extends RuntimeException {

    private final ErrorCode errorCode;

    // 생성자 오버로딩을 통해 유연한 커스텀 예외 처리
    public GameRuleException(ErrorCode errorCode, String detailMessage) {
        super(detailMessage);
        this.errorCode = errorCode;
    }

    public GameRuleException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMessage());
    }

    public ErrorCode getErrorCode() { return errorCode;}

}