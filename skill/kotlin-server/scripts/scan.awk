BEGIN {
    findings = 0
    in_suspend = 0
    in_catch = 0
    catch_line = 0
    catch_rethrows = 0
    in_flow = 0
    flow_line = 0
    flow_safe = 0
}

FNR == 1 {
    flush_pending()
    in_suspend = 0
    current_file = FILENAME
}

function flush_pending() {
    if (in_catch == 1) {
        if (catch_rethrows == 0) {
            printf "%s:%d: SK037-R03 Catching Exception/Throwable in suspend without rethrowing CancellationException\n", current_file, catch_line
            findings = 1
        }
        in_catch = 0
    }
    if (in_flow == 1) {
        if (flow_safe == 0) {
            printf "%s:%d: SK037-R05 Flow builder without flowOn or catch\n", current_file, flow_line
            findings = 1
        }
        in_flow = 0
    }
}

{
    line = $0
    sub(/\/\/.*/, "", line)

    if (line ~ /suspend[ 	]+fun[ 	]/ || line ~ /@(GetMapping|PostMapping|PutMapping|DeleteMapping)/ || line ~ /(get|post|put|delete)\("[^"]*"\)[ 	]*\{/) {
        in_suspend = 1
    }

    if (line ~ /GlobalScope[ 	]*\.[ 	]*(launch|async)/) {
        printf "%s:%d: SK037-R01 GlobalScope.launch/async breaks structured concurrency\n", FILENAME, FNR
        findings = 1
    }

    if (in_suspend == 1 && line ~ /runBlocking[ 	]*(\(|\{)/) {
        printf "%s:%d: SK037-R02 runBlocking inside suspend function or handler\n", FILENAME, FNR
        findings = 1
    }

    if (in_suspend == 1 && line ~ /catch[ 	]*\([A-Za-z0-9_]+[ 	]*:[ 	]*(Exception|Throwable)\)/) {
        if (in_catch == 1 && catch_rethrows == 0) {
            printf "%s:%d: SK037-R03 Catching Exception/Throwable in suspend without rethrowing CancellationException\n", FILENAME, catch_line
            findings = 1
        }
        in_catch = 1
        catch_line = FNR
        catch_rethrows = 0
    }

    if (in_catch == 1) {
        if (line ~ /CancellationException/ || line ~ /ensureActive[ 	]*\(/) {
            catch_rethrows = 1
        }
    }

    if (in_suspend == 1 && (line ~ /Thread\.sleep[ 	]*\(/ || line ~ /DriverManager\.getConnection/ || line ~ /Files\.(readString|readAllBytes|write)/)) {
        printf "%s:%d: SK037-R04 Blocking call inside coroutine without IO dispatcher\n", FILENAME, FNR
        findings = 1
    }

    if (line ~ /(^|[^A-Za-z0-9_])(flow|channelFlow|callbackFlow)[ 	]*\{/) {
        if (in_flow == 1 && flow_safe == 0) {
            printf "%s:%d: SK037-R05 Flow builder without flowOn or catch\n", FILENAME, flow_line
            findings = 1
        }
        in_flow = 1
        flow_line = FNR
        flow_safe = 0
    }

    if (in_flow == 1 && (line ~ /\.flowOn[ 	]*\(/ || line ~ /\.catch[ 	]*\{/)) {
        flow_safe = 1
    }

    if (line ~ /CoroutineScope[ 	]*\([^)]*\)[ 	]*\.[ 	]*(launch|async)/ || line ~ /(Job|SupervisorJob)[ 	]*\([ 	]*\)[ 	]*\.[ 	]*(launch|async)/) {
        printf "%s:%d: SK037-R06 Orphan launch without owning CoroutineScope\n", FILENAME, FNR
        findings = 1
    }

    if (in_suspend == 1 && line ~ /Dispatchers\.IO/ && line !~ /fun[ 	].*Dispatchers\.IO/) {
        printf "%s:%d: SK037-R07 Hardcoded Dispatchers.IO inside function body\n", FILENAME, FNR
        findings = 1
    }
}

END {
    flush_pending()
    if (findings != 0) {
        exit 1
    }
    exit 0
}
