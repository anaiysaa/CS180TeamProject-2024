# README

## How to compile and run
_javac_ all existing files and then run Main.java to start the server if you want to run any txt files, otherwise
our tests run as is.

To compile this

## Submission

Shay Manor - Submitted Vocareum workspace

## Project Description

Main
Main is our server that we are running and makes a new threaded client everytime a device connects. If a user fails to
connect a message is sent to the device. It is related to Client as it is the reason for client initialization and its
respective test class for testing.

Client
The client class represents a new connection to the server. Anytime a device connects to the server it is initiated.
with a socket.
Any time a device connects to the server it is then added to client.java and is processed. The only relation client has
is with Main the server and its respective test class for testing.

DatabaseReader
The databaseReader has many methods in order to store and output txt files. The read methods take in txt files and add
each user or message to an arrayList. This array list can be written out with the write methods to different txt files.
A create user method has also been implemented to insure consistency with each data input. The Database has a relation
to both the to the message and user class as it processes both and creates them with the data in the txt files. It also
has its own test file

Message
The message class creates a message object which contains a reader, a sender, and a message. A to String method is present
in order to correctly print information contained in the message. Class relation includes the databaseReader (previously explained)
and its test file.

User
Makes a user object with an image, a username, a password, a friends list, and a blocked list. Similar to the message class
this class has a toString for outputs and constructors for object creation. Relations included its test case and the databaseReader.

DatabaseReaderTests
Tests the constructor to ensure that the DatabaseReader is made correctly and then runs tests on every method to ensure the correct
output is being returned. If not messages are made for corresponding issues in the output. The file relates to the DatabaseReader file as
it is the test for it.


MessageTests
Tests the constructor, the getter and setter methods and the output to ensure every part of this class is being handled as expected.
If any part of these tests fail a respected message is displayed. It relates to the message class.

UserTests
Tests the constructor, the getter and setter methods and the output to ensure every part of this class is being handled as expected.
If any part of these tests fail a respected message is displayed. It relates to the user class.