# AIS Dark Vessel Tracker

A maritime surveillance system that monitors global vessel movements to detect suspicious behavior patterns, particularly vessels that disable their AIS transponders.

There are two simulated routes: one circumnavigating Africa and one Simulating suspicious fishing activities in the South China Sea.

The Source was supposed to be the public AIS system API, but the only free AIS API provider I have found was the Norwegian Costal Administration, but it had internal issues and stopped working. I then had to simulate the API results in a custom Flink Source. 

The waypoints in the mock source are slightly off, sometimes the vessels may go on land, it's normal behaviour.
The speeds are increased to thousands of knots to show some movement in the frontend Map.

The Map shows the real-time positions of Vessels, and the Vessel tab shows a list of all Vessels.
The Alert System will show when Ships go Dark and the Risk score attributed to how suspicious the activity is, since it wasn't the point I didn't implement a sophisticated risk score system. Realistically, the positions data would be fed to a more sophisticated model.

## To Run the system

The only prerequisite on Mac is to have Docker Desktop installed; on Windows you will also need WSL
Just run the deploy-all.sh in Terminal on Mac or double-click deploy-all.bat on Windows,
I have not tested the .bat script in Windows or using an Intel Mac, so let me know if there are any problems. contact 187 04247400

the frontend will be available on localhost:3000

Because of the complicated architecture requiring a database, zookeeper, Kafka, Flink Job and Task Manager, I have yet to deploy it on Cloud.

## Architecture

- **Flink Pipeline**: Real-time stream processing for AIS data with direct TimescaleDB writes
- **Spring Boot Backend**: REST API for data access and management
- **React Frontend**: Interactive web interface with map visualization
- **PostgreSQL + TimescaleDB**: Time-series optimized storage for vessel positions with automatic compression and retention
 I used timescaleDB to combine a business Database with an OLAP database in one for easier deployment
- **Apache Kafka**: Message queue for dark period events and alerts