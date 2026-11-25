package model;


import lombok.*;

import java.util.*;

@Getter
@Setter
@RequiredArgsConstructor
@ToString(of = {"userId" , "username"})
public class User {

    private int userId;
    private final String username;
    private String password;

    private final Set<Integer> contactIds = new LinkedHashSet<>();
    private final Deque<Message> sentMessages = new ArrayDeque<>();
    private final List<Message> receivedMessages = new ArrayList<>();
    private final Set<Integer> favoriteMessageIds = new LinkedHashSet<>();

    public User(int userId , String username, String password) {
        this.userId = userId;
        this.username = username;
        this.password = password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {return true;}
        if (!(o instanceof User other)) {return false;}
        return userId != 0 ? userId == other.userId : Objects.equals(username, other.username);
    }

    @Override
    public int hashCode() {
        return userId != 0 ? Integer.hashCode(userId) : Objects.hashCode(username);
    }
}
