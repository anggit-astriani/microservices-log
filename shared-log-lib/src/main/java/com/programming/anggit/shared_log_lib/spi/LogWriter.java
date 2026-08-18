package com.programming.anggit.shared_log_lib.spi;

import com.programming.anggit.shared_log_lib.model.LogEvent;

public interface LogWriter {

    void write(LogEvent event);
}
