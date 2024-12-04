# README

## How to compile and run

_javac_ all existing files and then run Main.java to start the server if you want to run any txt files, otherwise
our tests run as is.

## Submission

Shay Manor - Submitted Vocareum workspace

## Project Description

Server:
The server implements runnable so everytime a new client connects they are sent on their own thread to access the
database. Server uses a singular static database object to run one database that all client threads connect to. 
Based on commands sent from client, it searches, updates, and sends information back from database.

Client: 
The client allows a user to connect and send information to the server. All commands have been coded as methods
and will be implemented in the GUI phase, where a method will be called based on the button pressed. Currently
only an exit method using scanner has been implemented as an example of how methods will be called but with the GUI, 
but methods are tested in client tests.
Possible commands include:
- registration (only unique usernames are allowed)
- login
- getMessages (to be used when client opens a chat log to display messages)
- sendMessage
- deleteMessage
- SearchUser (to be used to pull up chat log)
- getUser
- setProfilePicture
- and other helper methods

DatabaseReader:
The databaseReader has many methods in order to store and output txt files and arraylists using the Message and User
classes. The read methods take in a txt files and add
each user or message to an arrayList. This array list can be written out with the write methods to different txt files.
Add user and add message methods have been implemented to allow new user registration and update the message list when
new messages are sent.
A delete message method has also been implemented to take in a message ID and find a matching message to delete it.
Message Ids are tracked using a static atomic integer allowing a new ID for each message ever sent. Several overloaded
add methods have been implemented to account for different possible inputs. It also has a connected test file. New support
for photo messaging has been implemented into this method using encode and decode photo methods.
The readMessages method has also been updated based on phase 1 grading to not read messages if the reciver
has blocked the sender. The method does not check if the reciever and sender are friends, instead that will be checked in the GUI 
and display messages differently, but still read the message even if they are not friends (similar to instagram).

Message:
The message class creates a message object which contains a unique message ID, a reader, a sender, a message, and potentially
a photo. The unique ID is based on the database reader's static atomic integer that updates everytime a new message is sent. A toString method is present
in order to correctly print information contained in the message. Class relation includes the databaseReader (previously
explained) and its test file. This method has been updated to include getter and setter methods for photo data and encode and
decode methods. When a message encodes data, it can be passed in as either an encoded string
of a byte[] array that is then encoded. If a messege doesn't have a photo it stores a string "None", that will
be used to ignore photo display in the GUI.

User:
Makes a user object with a profile picture image, a username, a password, a friends list, and a blocked list. Similar
to the message class this class has a toString for outputs and constructors for object creation. Relations included its test case and the
databaseReader. It has been updated with previously mentioned photo encoding/decoding support methods which store user profile
pictures or "None"/null if a user has no selected profile picture. If there is no selected profile picture, in the GUI phase
it will display a default picture.

DatabaseReaderTests:
Tests the constructor to ensure that the DatabaseReader is made correctly and then runs tests on every method to ensure
the correct
output is being returned. If not messages are made for corresponding issues in the output. The file relates to the
DatabaseReader file as it is the test for it.

MessageTests:
Tests the constructor, the getter and setter methods and the output to ensure every part of this class is being handled
as expected.
If any part of these tests fail a respected message is displayed.

UserTests:
Tests the constructor, the getter and setter methods, add blocked user method, add friend method, and each output to
ensure every part of this class is being handled as expected.
If any part of these tests fail a respected message is displayed.

ClientTests:
Tests Client connection to server as well as basic commands and how they would work when
information is sent to server.

Interfaces:
All classes have a connected interface that established expected fields and methods

- DatabaseReaderInterface
- MessageInterface
- UserInterface
- Server Interface
- ClientInterface