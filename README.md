# IncidentIQ | Blanket dispatch
Winter Hacks 2026 · Shivam Singh

A winter relief coordinator has 80 blankets and requests for 110. When another shelter calls, who can receive stock now and how much should volunteers collect next?

IncidentIQ turns one inventory count and a queue of shelter requests into an editable dispatch plan. The coordinator assigns priority and enters minutes already waiting. The planner sorts by priority first, then longest wait, preserving input order for ties. Each stop gets as many blankets as possible up to its request. The dispatch note records the unmet quantity at every stop. A stock change recomputes the entire plan. Only enter stock and requests for the current, unshipped run.

## Run
Install [Amazon Corretto 17 JDK](https://aws.amazon.com/corretto/) and open a terminal inside this directory. Confirm that java -version reports Corretto. Run:

    java IncidentIQ.java test
    java IncidentIQ.java

Open http://127.0.0.1:8787 in your browser. Stop with Ctrl+C. No build system, AWS account, API keys, third-party libraries or internet access needed after installation.

## AWS technology
Amazon Corretto runs the Java HTTP server and allocation algorithm locally. The browser POSTs the stock count and numeric request fields to /plan. The Java engine validates, sorts and returns request indexes, allocations and shortages. Location labels stay in the browser. The footer reads the actual Java runtime version. No cloud deployment.

## Try it
Start with the fictional Ahmedabad examples. Add Sabarmati shelter, 15 blankets, urgent, waiting 35 minutes. The new request ranks second. Change stock to 100 and open Dispatch note. The total missing should be 25. At 130 the surplus is five.

## Limits
Single operator, one run, up to 100 requests. Waiting times are entered manually. Reloading discards edits. No live shelter data, delivery tracking or automatic messaging. Lower-priority stops can receive nothing. Review allocations before dispatch. Use location labels without personal details.

## Credits
AI assistance: OpenAI ChatGPT (GPT-6.3 Astra) generated the implementation, tests, demo and documentation. Built using Amazon Corretto and standard web APIs. Demo created with Playwright, Chromium and FFmpeg. All scenarios are illustrative.
