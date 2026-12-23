package com.examsov.ultimate;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ExamDao_Impl implements ExamDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Project> __insertionAdapterOfProject;

  private final EntityInsertionAdapter<Source> __insertionAdapterOfSource;

  private final EntityInsertionAdapter<Question> __insertionAdapterOfQuestion;

  private final EntityInsertionAdapter<Attempt> __insertionAdapterOfAttempt;

  private final EntityDeletionOrUpdateAdapter<Project> __updateAdapterOfProject;

  private final EntityDeletionOrUpdateAdapter<Source> __updateAdapterOfSource;

  private final EntityDeletionOrUpdateAdapter<Question> __updateAdapterOfQuestion;

  private final SharedSQLiteStatement __preparedStmtOfDeleteProject;

  private final SharedSQLiteStatement __preparedStmtOfDeleteProjectSources;

  private final SharedSQLiteStatement __preparedStmtOfDeleteProjectQuestions;

  private final SharedSQLiteStatement __preparedStmtOfDeleteProjectAttempts;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSource;

  private final SharedSQLiteStatement __preparedStmtOfDeleteSourceQuestions;

  public ExamDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProject = new EntityInsertionAdapter<Project>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `projects` (`id`,`examName`,`syllabus`,`createdAt`) VALUES (nullif(?, 0),?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Project entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getExamName());
        statement.bindString(3, entity.getSyllabus());
        statement.bindLong(4, entity.getCreatedAt());
      }
    };
    this.__insertionAdapterOfSource = new EntityInsertionAdapter<Source>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `sources` (`id`,`projectId`,`name`,`kind`,`origin`,`text`,`status`,`note`,`addedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Source entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProjectId());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getKind());
        statement.bindString(5, entity.getOrigin());
        statement.bindString(6, entity.getText());
        statement.bindString(7, entity.getStatus());
        statement.bindString(8, entity.getNote());
        statement.bindLong(9, entity.getAddedAt());
      }
    };
    this.__insertionAdapterOfQuestion = new EntityInsertionAdapter<Question>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `questions` (`id`,`projectId`,`sourceId`,`sourceName`,`number`,`text`,`options`,`answer`,`answerSource`,`explanation`,`page`,`label`,`duplicate`,`bookmarked`,`attempts`,`wrong`,`lastCorrect`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Question entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProjectId());
        statement.bindLong(3, entity.getSourceId());
        statement.bindString(4, entity.getSourceName());
        statement.bindString(5, entity.getNumber());
        statement.bindString(6, entity.getText());
        statement.bindString(7, entity.getOptions());
        if (entity.getAnswer() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getAnswer());
        }
        statement.bindString(9, entity.getAnswerSource());
        if (entity.getExplanation() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getExplanation());
        }
        statement.bindLong(11, entity.getPage());
        statement.bindString(12, entity.getLabel());
        final int _tmp = entity.getDuplicate() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.getBookmarked() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
        statement.bindLong(15, entity.getAttempts());
        statement.bindLong(16, entity.getWrong());
        final Integer _tmp_2 = entity.getLastCorrect() == null ? null : (entity.getLastCorrect() ? 1 : 0);
        if (_tmp_2 == null) {
          statement.bindNull(17);
        } else {
          statement.bindLong(17, _tmp_2);
        }
      }
    };
    this.__insertionAdapterOfAttempt = new EntityInsertionAdapter<Attempt>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `attempts` (`id`,`projectId`,`total`,`correct`,`skipped`,`durationSec`,`ts`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Attempt entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProjectId());
        statement.bindLong(3, entity.getTotal());
        statement.bindLong(4, entity.getCorrect());
        statement.bindLong(5, entity.getSkipped());
        statement.bindLong(6, entity.getDurationSec());
        statement.bindLong(7, entity.getTs());
      }
    };
    this.__updateAdapterOfProject = new EntityDeletionOrUpdateAdapter<Project>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `projects` SET `id` = ?,`examName` = ?,`syllabus` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Project entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getExamName());
        statement.bindString(3, entity.getSyllabus());
        statement.bindLong(4, entity.getCreatedAt());
        statement.bindLong(5, entity.getId());
      }
    };
    this.__updateAdapterOfSource = new EntityDeletionOrUpdateAdapter<Source>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `sources` SET `id` = ?,`projectId` = ?,`name` = ?,`kind` = ?,`origin` = ?,`text` = ?,`status` = ?,`note` = ?,`addedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Source entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProjectId());
        statement.bindString(3, entity.getName());
        statement.bindString(4, entity.getKind());
        statement.bindString(5, entity.getOrigin());
        statement.bindString(6, entity.getText());
        statement.bindString(7, entity.getStatus());
        statement.bindString(8, entity.getNote());
        statement.bindLong(9, entity.getAddedAt());
        statement.bindLong(10, entity.getId());
      }
    };
    this.__updateAdapterOfQuestion = new EntityDeletionOrUpdateAdapter<Question>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `questions` SET `id` = ?,`projectId` = ?,`sourceId` = ?,`sourceName` = ?,`number` = ?,`text` = ?,`options` = ?,`answer` = ?,`answerSource` = ?,`explanation` = ?,`page` = ?,`label` = ?,`duplicate` = ?,`bookmarked` = ?,`attempts` = ?,`wrong` = ?,`lastCorrect` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final Question entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getProjectId());
        statement.bindLong(3, entity.getSourceId());
        statement.bindString(4, entity.getSourceName());
        statement.bindString(5, entity.getNumber());
        statement.bindString(6, entity.getText());
        statement.bindString(7, entity.getOptions());
        if (entity.getAnswer() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getAnswer());
        }
        statement.bindString(9, entity.getAnswerSource());
        if (entity.getExplanation() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getExplanation());
        }
        statement.bindLong(11, entity.getPage());
        statement.bindString(12, entity.getLabel());
        final int _tmp = entity.getDuplicate() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.getBookmarked() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
        statement.bindLong(15, entity.getAttempts());
        statement.bindLong(16, entity.getWrong());
        final Integer _tmp_2 = entity.getLastCorrect() == null ? null : (entity.getLastCorrect() ? 1 : 0);
        if (_tmp_2 == null) {
          statement.bindNull(17);
        } else {
          statement.bindLong(17, _tmp_2);
        }
        statement.bindLong(18, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteProject = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM projects WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteProjectSources = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM sources WHERE projectId=?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteProjectQuestions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM questions WHERE projectId=?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteProjectAttempts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM attempts WHERE projectId=?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteSource = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM sources WHERE id=?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteSourceQuestions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM questions WHERE sourceId=?";
        return _query;
      }
    };
  }

  @Override
  public Object insertProject(final Project p, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProject.insertAndReturnId(p);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertSource(final Source s, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSource.insertAndReturnId(s);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertQuestions(final List<Question> q,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuestion.insert(q);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAttempt(final Attempt a, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAttempt.insert(a);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateProject(final Project p, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfProject.handle(p);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateSource(final Source s, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSource.handle(s);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateQuestion(final Question q, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfQuestion.handle(q);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteProject(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteProject.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteProject.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteProjectSources(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteProjectSources.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteProjectSources.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteProjectQuestions(final long id,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteProjectQuestions.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteProjectQuestions.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteProjectAttempts(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteProjectAttempts.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteProjectAttempts.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSource(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSource.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteSource.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteSourceQuestions(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteSourceQuestions.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteSourceQuestions.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Project>> projects() {
    final String _sql = "SELECT * FROM projects ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"projects"}, new Callable<List<Project>>() {
      @Override
      @NonNull
      public List<Project> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfExamName = CursorUtil.getColumnIndexOrThrow(_cursor, "examName");
          final int _cursorIndexOfSyllabus = CursorUtil.getColumnIndexOrThrow(_cursor, "syllabus");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<Project> _result = new ArrayList<Project>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Project _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpExamName;
            _tmpExamName = _cursor.getString(_cursorIndexOfExamName);
            final String _tmpSyllabus;
            _tmpSyllabus = _cursor.getString(_cursorIndexOfSyllabus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new Project(_tmpId,_tmpExamName,_tmpSyllabus,_tmpCreatedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object projectNow(final long id, final Continuation<? super Project> $completion) {
    final String _sql = "SELECT * FROM projects WHERE id=?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Project>() {
      @Override
      @Nullable
      public Project call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfExamName = CursorUtil.getColumnIndexOrThrow(_cursor, "examName");
          final int _cursorIndexOfSyllabus = CursorUtil.getColumnIndexOrThrow(_cursor, "syllabus");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final Project _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpExamName;
            _tmpExamName = _cursor.getString(_cursorIndexOfExamName);
            final String _tmpSyllabus;
            _tmpSyllabus = _cursor.getString(_cursorIndexOfSyllabus);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new Project(_tmpId,_tmpExamName,_tmpSyllabus,_tmpCreatedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Source>> sources(final long pid) {
    final String _sql = "SELECT * FROM sources WHERE projectId=? ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, pid);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"sources"}, new Callable<List<Source>>() {
      @Override
      @NonNull
      public List<Source> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfOrigin = CursorUtil.getColumnIndexOrThrow(_cursor, "origin");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
          final List<Source> _result = new ArrayList<Source>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Source _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProjectId;
            _tmpProjectId = _cursor.getLong(_cursorIndexOfProjectId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpOrigin;
            _tmpOrigin = _cursor.getString(_cursorIndexOfOrigin);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            _item = new Source(_tmpId,_tmpProjectId,_tmpName,_tmpKind,_tmpOrigin,_tmpText,_tmpStatus,_tmpNote,_tmpAddedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object sourcesNow(final long pid, final Continuation<? super List<Source>> $completion) {
    final String _sql = "SELECT * FROM sources WHERE projectId=?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, pid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Source>>() {
      @Override
      @NonNull
      public List<Source> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfKind = CursorUtil.getColumnIndexOrThrow(_cursor, "kind");
          final int _cursorIndexOfOrigin = CursorUtil.getColumnIndexOrThrow(_cursor, "origin");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfAddedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "addedAt");
          final List<Source> _result = new ArrayList<Source>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Source _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProjectId;
            _tmpProjectId = _cursor.getLong(_cursorIndexOfProjectId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpKind;
            _tmpKind = _cursor.getString(_cursorIndexOfKind);
            final String _tmpOrigin;
            _tmpOrigin = _cursor.getString(_cursorIndexOfOrigin);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final long _tmpAddedAt;
            _tmpAddedAt = _cursor.getLong(_cursorIndexOfAddedAt);
            _item = new Source(_tmpId,_tmpProjectId,_tmpName,_tmpKind,_tmpOrigin,_tmpText,_tmpStatus,_tmpNote,_tmpAddedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Question>> questions(final long pid) {
    final String _sql = "SELECT * FROM questions WHERE projectId=? ORDER BY sourceId, id";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, pid);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"questions"}, new Callable<List<Question>>() {
      @Override
      @NonNull
      public List<Question> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfSourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceId");
          final int _cursorIndexOfSourceName = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceName");
          final int _cursorIndexOfNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "number");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfOptions = CursorUtil.getColumnIndexOrThrow(_cursor, "options");
          final int _cursorIndexOfAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "answer");
          final int _cursorIndexOfAnswerSource = CursorUtil.getColumnIndexOrThrow(_cursor, "answerSource");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfPage = CursorUtil.getColumnIndexOrThrow(_cursor, "page");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfDuplicate = CursorUtil.getColumnIndexOrThrow(_cursor, "duplicate");
          final int _cursorIndexOfBookmarked = CursorUtil.getColumnIndexOrThrow(_cursor, "bookmarked");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfWrong = CursorUtil.getColumnIndexOrThrow(_cursor, "wrong");
          final int _cursorIndexOfLastCorrect = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCorrect");
          final List<Question> _result = new ArrayList<Question>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Question _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProjectId;
            _tmpProjectId = _cursor.getLong(_cursorIndexOfProjectId);
            final long _tmpSourceId;
            _tmpSourceId = _cursor.getLong(_cursorIndexOfSourceId);
            final String _tmpSourceName;
            _tmpSourceName = _cursor.getString(_cursorIndexOfSourceName);
            final String _tmpNumber;
            _tmpNumber = _cursor.getString(_cursorIndexOfNumber);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpOptions;
            _tmpOptions = _cursor.getString(_cursorIndexOfOptions);
            final String _tmpAnswer;
            if (_cursor.isNull(_cursorIndexOfAnswer)) {
              _tmpAnswer = null;
            } else {
              _tmpAnswer = _cursor.getString(_cursorIndexOfAnswer);
            }
            final String _tmpAnswerSource;
            _tmpAnswerSource = _cursor.getString(_cursorIndexOfAnswerSource);
            final String _tmpExplanation;
            if (_cursor.isNull(_cursorIndexOfExplanation)) {
              _tmpExplanation = null;
            } else {
              _tmpExplanation = _cursor.getString(_cursorIndexOfExplanation);
            }
            final int _tmpPage;
            _tmpPage = _cursor.getInt(_cursorIndexOfPage);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final boolean _tmpDuplicate;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfDuplicate);
            _tmpDuplicate = _tmp != 0;
            final boolean _tmpBookmarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfBookmarked);
            _tmpBookmarked = _tmp_1 != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final int _tmpWrong;
            _tmpWrong = _cursor.getInt(_cursorIndexOfWrong);
            final Boolean _tmpLastCorrect;
            final Integer _tmp_2;
            if (_cursor.isNull(_cursorIndexOfLastCorrect)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getInt(_cursorIndexOfLastCorrect);
            }
            _tmpLastCorrect = _tmp_2 == null ? null : _tmp_2 != 0;
            _item = new Question(_tmpId,_tmpProjectId,_tmpSourceId,_tmpSourceName,_tmpNumber,_tmpText,_tmpOptions,_tmpAnswer,_tmpAnswerSource,_tmpExplanation,_tmpPage,_tmpLabel,_tmpDuplicate,_tmpBookmarked,_tmpAttempts,_tmpWrong,_tmpLastCorrect);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object questionsNow(final long pid,
      final Continuation<? super List<Question>> $completion) {
    final String _sql = "SELECT * FROM questions WHERE projectId=?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, pid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Question>>() {
      @Override
      @NonNull
      public List<Question> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfSourceId = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceId");
          final int _cursorIndexOfSourceName = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceName");
          final int _cursorIndexOfNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "number");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final int _cursorIndexOfOptions = CursorUtil.getColumnIndexOrThrow(_cursor, "options");
          final int _cursorIndexOfAnswer = CursorUtil.getColumnIndexOrThrow(_cursor, "answer");
          final int _cursorIndexOfAnswerSource = CursorUtil.getColumnIndexOrThrow(_cursor, "answerSource");
          final int _cursorIndexOfExplanation = CursorUtil.getColumnIndexOrThrow(_cursor, "explanation");
          final int _cursorIndexOfPage = CursorUtil.getColumnIndexOrThrow(_cursor, "page");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfDuplicate = CursorUtil.getColumnIndexOrThrow(_cursor, "duplicate");
          final int _cursorIndexOfBookmarked = CursorUtil.getColumnIndexOrThrow(_cursor, "bookmarked");
          final int _cursorIndexOfAttempts = CursorUtil.getColumnIndexOrThrow(_cursor, "attempts");
          final int _cursorIndexOfWrong = CursorUtil.getColumnIndexOrThrow(_cursor, "wrong");
          final int _cursorIndexOfLastCorrect = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCorrect");
          final List<Question> _result = new ArrayList<Question>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Question _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProjectId;
            _tmpProjectId = _cursor.getLong(_cursorIndexOfProjectId);
            final long _tmpSourceId;
            _tmpSourceId = _cursor.getLong(_cursorIndexOfSourceId);
            final String _tmpSourceName;
            _tmpSourceName = _cursor.getString(_cursorIndexOfSourceName);
            final String _tmpNumber;
            _tmpNumber = _cursor.getString(_cursorIndexOfNumber);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            final String _tmpOptions;
            _tmpOptions = _cursor.getString(_cursorIndexOfOptions);
            final String _tmpAnswer;
            if (_cursor.isNull(_cursorIndexOfAnswer)) {
              _tmpAnswer = null;
            } else {
              _tmpAnswer = _cursor.getString(_cursorIndexOfAnswer);
            }
            final String _tmpAnswerSource;
            _tmpAnswerSource = _cursor.getString(_cursorIndexOfAnswerSource);
            final String _tmpExplanation;
            if (_cursor.isNull(_cursorIndexOfExplanation)) {
              _tmpExplanation = null;
            } else {
              _tmpExplanation = _cursor.getString(_cursorIndexOfExplanation);
            }
            final int _tmpPage;
            _tmpPage = _cursor.getInt(_cursorIndexOfPage);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final boolean _tmpDuplicate;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfDuplicate);
            _tmpDuplicate = _tmp != 0;
            final boolean _tmpBookmarked;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfBookmarked);
            _tmpBookmarked = _tmp_1 != 0;
            final int _tmpAttempts;
            _tmpAttempts = _cursor.getInt(_cursorIndexOfAttempts);
            final int _tmpWrong;
            _tmpWrong = _cursor.getInt(_cursorIndexOfWrong);
            final Boolean _tmpLastCorrect;
            final Integer _tmp_2;
            if (_cursor.isNull(_cursorIndexOfLastCorrect)) {
              _tmp_2 = null;
            } else {
              _tmp_2 = _cursor.getInt(_cursorIndexOfLastCorrect);
            }
            _tmpLastCorrect = _tmp_2 == null ? null : _tmp_2 != 0;
            _item = new Question(_tmpId,_tmpProjectId,_tmpSourceId,_tmpSourceName,_tmpNumber,_tmpText,_tmpOptions,_tmpAnswer,_tmpAnswerSource,_tmpExplanation,_tmpPage,_tmpLabel,_tmpDuplicate,_tmpBookmarked,_tmpAttempts,_tmpWrong,_tmpLastCorrect);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<Attempt>> attempts(final long pid) {
    final String _sql = "SELECT * FROM attempts WHERE projectId=? ORDER BY ts DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, pid);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"attempts"}, new Callable<List<Attempt>>() {
      @Override
      @NonNull
      public List<Attempt> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfCorrect = CursorUtil.getColumnIndexOrThrow(_cursor, "correct");
          final int _cursorIndexOfSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "skipped");
          final int _cursorIndexOfDurationSec = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSec");
          final int _cursorIndexOfTs = CursorUtil.getColumnIndexOrThrow(_cursor, "ts");
          final List<Attempt> _result = new ArrayList<Attempt>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Attempt _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProjectId;
            _tmpProjectId = _cursor.getLong(_cursorIndexOfProjectId);
            final int _tmpTotal;
            _tmpTotal = _cursor.getInt(_cursorIndexOfTotal);
            final int _tmpCorrect;
            _tmpCorrect = _cursor.getInt(_cursorIndexOfCorrect);
            final int _tmpSkipped;
            _tmpSkipped = _cursor.getInt(_cursorIndexOfSkipped);
            final int _tmpDurationSec;
            _tmpDurationSec = _cursor.getInt(_cursorIndexOfDurationSec);
            final long _tmpTs;
            _tmpTs = _cursor.getLong(_cursorIndexOfTs);
            _item = new Attempt(_tmpId,_tmpProjectId,_tmpTotal,_tmpCorrect,_tmpSkipped,_tmpDurationSec,_tmpTs);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object attemptsNow(final long pid, final Continuation<? super List<Attempt>> $completion) {
    final String _sql = "SELECT * FROM attempts WHERE projectId=?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, pid);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Attempt>>() {
      @Override
      @NonNull
      public List<Attempt> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProjectId = CursorUtil.getColumnIndexOrThrow(_cursor, "projectId");
          final int _cursorIndexOfTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "total");
          final int _cursorIndexOfCorrect = CursorUtil.getColumnIndexOrThrow(_cursor, "correct");
          final int _cursorIndexOfSkipped = CursorUtil.getColumnIndexOrThrow(_cursor, "skipped");
          final int _cursorIndexOfDurationSec = CursorUtil.getColumnIndexOrThrow(_cursor, "durationSec");
          final int _cursorIndexOfTs = CursorUtil.getColumnIndexOrThrow(_cursor, "ts");
          final List<Attempt> _result = new ArrayList<Attempt>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Attempt _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpProjectId;
            _tmpProjectId = _cursor.getLong(_cursorIndexOfProjectId);
            final int _tmpTotal;
            _tmpTotal = _cursor.getInt(_cursorIndexOfTotal);
            final int _tmpCorrect;
            _tmpCorrect = _cursor.getInt(_cursorIndexOfCorrect);
            final int _tmpSkipped;
            _tmpSkipped = _cursor.getInt(_cursorIndexOfSkipped);
            final int _tmpDurationSec;
            _tmpDurationSec = _cursor.getInt(_cursorIndexOfDurationSec);
            final long _tmpTs;
            _tmpTs = _cursor.getLong(_cursorIndexOfTs);
            _item = new Attempt(_tmpId,_tmpProjectId,_tmpTotal,_tmpCorrect,_tmpSkipped,_tmpDurationSec,_tmpTs);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
