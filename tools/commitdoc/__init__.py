"""Commit-record document generator for the debug_assist repository.

``kotlin_diff`` answers *what changed* (files, added / deleted / modified
Kotlin declarations, attributed from the -U0 diff), ``summarize`` turns that
into rule-based Chinese text, and ``docfile`` appends the result to
``docs/git提交记录文档.md`` without touching the sections already in it.

No third-party dependencies; everything runs on the Python standard library.
"""
