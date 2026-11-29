package model;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class Message {
    private int messageId;
    private int senderId;
    private int receiverId;
    private String content;
    private boolean isRead; // 0 = false, 1 = true
    private LocalDateTime sentAt;

    public Message(int senderId , int receiverId, String content) {
        this(0, senderId, receiverId, content, false, LocalDateTime.now());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {return true;}
        if (!(o instanceof Message other)) {return false;}
        return messageId != 0 && messageId == other.messageId;
    }

    @Override
    public int hashCode() {
        return messageId != 0 ? Integer.hashCode(messageId) : System.identityHashCode(this);
    }

}
