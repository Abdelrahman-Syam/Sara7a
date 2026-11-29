package service;

import model.Message;
import model.User;
import storage.DatabaseManager;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class ContactService {
    private final DatabaseManager databaseManager;
    private final MessageService messageService;

    public ContactService(DatabaseManager databaseManager, MessageService messageService) {
        if (databaseManager == null) {
            throw new IllegalArgumentException("Database manager must not be null");
        }
        if (messageService == null) {
            throw new IllegalArgumentException("Message service must not be null");
        }
        this.databaseManager = databaseManager;
        this.messageService = messageService;
    }

    public void addContact(int ownerId, int contactId) {
        messageService.validateUsers(ownerId, contactId);
        boolean hasReceivedMessage = databaseManager.getUsers().get(ownerId)
                .getReceivedMessages().stream()
                .anyMatch(message -> message.getSenderId() == contactId
                        && message.getReceiverId() == ownerId);
        if (!hasReceivedMessage) {
            throw new IllegalArgumentException(
                    "You can add this user only after they have sent you a message");
        }
        if (!databaseManager.getUsers().get(ownerId).getContactIds().add(contactId)) {
            throw new IllegalArgumentException("This user is already in your contacts");
        }
    }

    public void deleteContact(int ownerId, int contactId) {
        messageService.validateUsers(ownerId, contactId);
        databaseManager.getUsers().get(ownerId).getContactIds().remove(contactId);
        // Messages remain in each user's message collection after a contact is removed.
    }

    public List<MessageService.UserSummary> getContacts(int ownerId) {
        if (ownerId <= 0) throw new IllegalArgumentException("Owner ID must be positive");
        User owner = databaseManager.getUsers().get(ownerId);
        if (owner == null) throw new IllegalArgumentException("User does not exist: " + ownerId);

        return owner.getContactIds().stream()
                .map(databaseManager.getUsers()::get)
                .filter(contact -> contact != null)
                .map(contact -> new MessageService.UserSummary(
                        contact.getUserId(), contact.getUsername()))
                .sorted(Comparator
                        .<MessageService.UserSummary>comparingInt(contact ->
                                messageCount(ownerId, contact.userId())).reversed()
                        .thenComparing(MessageService.UserSummary::username,
                                String.CASE_INSENSITIVE_ORDER)
                        .thenComparingInt(MessageService.UserSummary::userId))
                .toList();
    }

    public Optional<MessageService.UserSummary> searchContact(int ownerId, String username) {
        if (ownerId <= 0) throw new IllegalArgumentException("Owner ID must be positive");
        if (username == null || username.isBlank()) return Optional.empty();
        String query = username.trim();
        return getContacts(ownerId).stream()
                .filter(contact -> contact.username().equalsIgnoreCase(query))
                .findFirst();
    }

    public boolean isContact(int ownerId, int contactId) {
        messageService.validateUsers(ownerId, contactId);
        return databaseManager.getUsers().get(ownerId).getContactIds().contains(contactId);
    }

    private int messageCount(int firstUserId, int secondUserId) {
        int sent = (int) databaseManager.getUsers().get(firstUserId).getSentMessages().stream()
                .filter(message -> message.getReceiverId() == secondUserId).count();
        int received = (int) databaseManager.getUsers().get(firstUserId).getReceivedMessages().stream()
                .filter(message -> message.getSenderId() == secondUserId).count();
        return sent + received;
    }
}
