# Observer Pattern Weather Station

The application simulates a weather station that publishes temperature, humidity, and atmospheric pressure to subscribed components. It runs a manual demonstration, then generates ten readings at one-second intervals.

## Run in Windows PowerShell

Use JDK 17 or later. Make sure that both **java** and **javac** on your PATH come from the JDK.

~~~powershell
New-Item -ItemType Directory -Force build | Out-Null
javac -encoding UTF-8 -d build (Get-ChildItem src -Filter *.java).FullName
java '-Dfile.encoding=UTF-8' -cp build Main
~~~

To run the tests, compile the application and test sources together.

~~~powershell
javac -encoding UTF-8 -d build (Get-ChildItem src,tests -Filter *.java).FullName
java -cp build WeatherStationTest
~~~

## Observer pattern

**WeatherStation** is the subject. It stores the latest readings and calls **update** on each subscribed **WeatherObserver** when **setMeasurements** runs. **CurrentConditionsDisplay** prints all three values, **TemperatureAlert** warns above 30 °C, and **TemperatureStatistics** reports the minimum, maximum, average, and count of the temperatures it receives.

The station keeps a list of the observer interface. Each concrete observer handles the readings in its own way. To add an observer, implement **WeatherObserver** and subscribe an instance. The statistics observer demonstrates this extension and joins after the three manual readings. It uses a running sum and count to calculate the average and reports the temperatures delivered to that instance.

**Main** controls the update interval and routes generated readings to the station. **WeatherDataGenerator** calculates the readings from its own time variable.

## UML class diagram and report

[View the UML diagram (PDF)](docs/uml.pdf). The editable TikZ diagram is in [uml-diagram.tex](docs/uml-diagram.tex). The [assignment report source](docs/main.tex) uses the same diagram.

To build the report and standalone diagram with pdfLaTeX, run the following from the repository root.

~~~powershell
Push-Location docs
pdflatex -halt-on-error main.tex
pdflatex -halt-on-error uml.tex
Pop-Location
~~~

## Manual console output

~~~text
--- First measurement ---
Current conditions:
Temperature: 24.5 °C
Humidity: 65.0 %
Pressure: 1013.2 hPa

--- Second measurement ---
Current conditions:
Temperature: 32.4 °C
Humidity: 52.0 %
Pressure: 1008.7 hPa
WARNING: High temperature: 32.4 °C

--- Third measurement ---
WARNING: High temperature: 35.2 °C
~~~
