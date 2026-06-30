#!/bin/bash
rm ./src/main/resources/xprs.sql.bz2
mysqldump --hex-blob --default-character-set=utf8 -f -B xprs | bzip2 -9 > ./src/main/resources/xprs.sql.bz2