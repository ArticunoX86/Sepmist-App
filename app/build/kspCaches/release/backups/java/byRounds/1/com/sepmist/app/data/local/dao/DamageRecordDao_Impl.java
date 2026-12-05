package com.sepmist.app.data.local.dao;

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
import com.sepmist.app.data.local.entity.DamageRecordEntity;
import java.lang.Class;
import java.lang.Exception;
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
public final class DamageRecordDao_Impl implements DamageRecordDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<DamageRecordEntity> __insertionAdapterOfDamageRecordEntity;

  private final EntityDeletionOrUpdateAdapter<DamageRecordEntity> __deletionAdapterOfDamageRecordEntity;

  private final EntityDeletionOrUpdateAdapter<DamageRecordEntity> __updateAdapterOfDamageRecordEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public DamageRecordDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfDamageRecordEntity = new EntityInsertionAdapter<DamageRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `damage_records` (`id`,`productId`,`clientOrSiteName`,`operatingEnvironment`,`issueDescription`,`rootCauseAnalysis`,`imageRelativePaths`,`recommendedReplacementProductId`,`recommendedReplacementVariantId`,`resolutionNotes`,`quotationId`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DamageRecordEntity entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getProductId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getProductId());
        }
        statement.bindString(3, entity.getClientOrSiteName());
        statement.bindString(4, entity.getOperatingEnvironment());
        statement.bindString(5, entity.getIssueDescription());
        statement.bindString(6, entity.getRootCauseAnalysis());
        statement.bindString(7, entity.getImageRelativePaths());
        if (entity.getRecommendedReplacementProductId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRecommendedReplacementProductId());
        }
        if (entity.getRecommendedReplacementVariantId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getRecommendedReplacementVariantId());
        }
        statement.bindString(10, entity.getResolutionNotes());
        if (entity.getQuotationId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getQuotationId());
        }
        statement.bindLong(12, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfDamageRecordEntity = new EntityDeletionOrUpdateAdapter<DamageRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `damage_records` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DamageRecordEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfDamageRecordEntity = new EntityDeletionOrUpdateAdapter<DamageRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `damage_records` SET `id` = ?,`productId` = ?,`clientOrSiteName` = ?,`operatingEnvironment` = ?,`issueDescription` = ?,`rootCauseAnalysis` = ?,`imageRelativePaths` = ?,`recommendedReplacementProductId` = ?,`recommendedReplacementVariantId` = ?,`resolutionNotes` = ?,`quotationId` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DamageRecordEntity entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getProductId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindLong(2, entity.getProductId());
        }
        statement.bindString(3, entity.getClientOrSiteName());
        statement.bindString(4, entity.getOperatingEnvironment());
        statement.bindString(5, entity.getIssueDescription());
        statement.bindString(6, entity.getRootCauseAnalysis());
        statement.bindString(7, entity.getImageRelativePaths());
        if (entity.getRecommendedReplacementProductId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRecommendedReplacementProductId());
        }
        if (entity.getRecommendedReplacementVariantId() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getRecommendedReplacementVariantId());
        }
        statement.bindString(10, entity.getResolutionNotes());
        if (entity.getQuotationId() == null) {
          statement.bindNull(11);
        } else {
          statement.bindLong(11, entity.getQuotationId());
        }
        statement.bindLong(12, entity.getCreatedAt());
        statement.bindLong(13, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM damage_records";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final DamageRecordEntity record,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfDamageRecordEntity.insertAndReturnId(record);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<DamageRecordEntity> records,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDamageRecordEntity.insert(records);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final DamageRecordEntity record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfDamageRecordEntity.handle(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final DamageRecordEntity record,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfDamageRecordEntity.handle(record);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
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
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<DamageRecordEntity>> getAllDamageRecords() {
    final String _sql = "SELECT * FROM damage_records ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"damage_records"}, new Callable<List<DamageRecordEntity>>() {
      @Override
      @NonNull
      public List<DamageRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfClientOrSiteName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientOrSiteName");
          final int _cursorIndexOfOperatingEnvironment = CursorUtil.getColumnIndexOrThrow(_cursor, "operatingEnvironment");
          final int _cursorIndexOfIssueDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDescription");
          final int _cursorIndexOfRootCauseAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "rootCauseAnalysis");
          final int _cursorIndexOfImageRelativePaths = CursorUtil.getColumnIndexOrThrow(_cursor, "imageRelativePaths");
          final int _cursorIndexOfRecommendedReplacementProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendedReplacementProductId");
          final int _cursorIndexOfRecommendedReplacementVariantId = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendedReplacementVariantId");
          final int _cursorIndexOfResolutionNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "resolutionNotes");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<DamageRecordEntity> _result = new ArrayList<DamageRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DamageRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Long _tmpProductId;
            if (_cursor.isNull(_cursorIndexOfProductId)) {
              _tmpProductId = null;
            } else {
              _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            }
            final String _tmpClientOrSiteName;
            _tmpClientOrSiteName = _cursor.getString(_cursorIndexOfClientOrSiteName);
            final String _tmpOperatingEnvironment;
            _tmpOperatingEnvironment = _cursor.getString(_cursorIndexOfOperatingEnvironment);
            final String _tmpIssueDescription;
            _tmpIssueDescription = _cursor.getString(_cursorIndexOfIssueDescription);
            final String _tmpRootCauseAnalysis;
            _tmpRootCauseAnalysis = _cursor.getString(_cursorIndexOfRootCauseAnalysis);
            final String _tmpImageRelativePaths;
            _tmpImageRelativePaths = _cursor.getString(_cursorIndexOfImageRelativePaths);
            final Long _tmpRecommendedReplacementProductId;
            if (_cursor.isNull(_cursorIndexOfRecommendedReplacementProductId)) {
              _tmpRecommendedReplacementProductId = null;
            } else {
              _tmpRecommendedReplacementProductId = _cursor.getLong(_cursorIndexOfRecommendedReplacementProductId);
            }
            final Long _tmpRecommendedReplacementVariantId;
            if (_cursor.isNull(_cursorIndexOfRecommendedReplacementVariantId)) {
              _tmpRecommendedReplacementVariantId = null;
            } else {
              _tmpRecommendedReplacementVariantId = _cursor.getLong(_cursorIndexOfRecommendedReplacementVariantId);
            }
            final String _tmpResolutionNotes;
            _tmpResolutionNotes = _cursor.getString(_cursorIndexOfResolutionNotes);
            final Long _tmpQuotationId;
            if (_cursor.isNull(_cursorIndexOfQuotationId)) {
              _tmpQuotationId = null;
            } else {
              _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new DamageRecordEntity(_tmpId,_tmpProductId,_tmpClientOrSiteName,_tmpOperatingEnvironment,_tmpIssueDescription,_tmpRootCauseAnalysis,_tmpImageRelativePaths,_tmpRecommendedReplacementProductId,_tmpRecommendedReplacementVariantId,_tmpResolutionNotes,_tmpQuotationId,_tmpCreatedAt);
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
  public Object getAllDamageRecordsSync(
      final Continuation<? super List<DamageRecordEntity>> $completion) {
    final String _sql = "SELECT * FROM damage_records ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<DamageRecordEntity>>() {
      @Override
      @NonNull
      public List<DamageRecordEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfClientOrSiteName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientOrSiteName");
          final int _cursorIndexOfOperatingEnvironment = CursorUtil.getColumnIndexOrThrow(_cursor, "operatingEnvironment");
          final int _cursorIndexOfIssueDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDescription");
          final int _cursorIndexOfRootCauseAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "rootCauseAnalysis");
          final int _cursorIndexOfImageRelativePaths = CursorUtil.getColumnIndexOrThrow(_cursor, "imageRelativePaths");
          final int _cursorIndexOfRecommendedReplacementProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendedReplacementProductId");
          final int _cursorIndexOfRecommendedReplacementVariantId = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendedReplacementVariantId");
          final int _cursorIndexOfResolutionNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "resolutionNotes");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<DamageRecordEntity> _result = new ArrayList<DamageRecordEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final DamageRecordEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Long _tmpProductId;
            if (_cursor.isNull(_cursorIndexOfProductId)) {
              _tmpProductId = null;
            } else {
              _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            }
            final String _tmpClientOrSiteName;
            _tmpClientOrSiteName = _cursor.getString(_cursorIndexOfClientOrSiteName);
            final String _tmpOperatingEnvironment;
            _tmpOperatingEnvironment = _cursor.getString(_cursorIndexOfOperatingEnvironment);
            final String _tmpIssueDescription;
            _tmpIssueDescription = _cursor.getString(_cursorIndexOfIssueDescription);
            final String _tmpRootCauseAnalysis;
            _tmpRootCauseAnalysis = _cursor.getString(_cursorIndexOfRootCauseAnalysis);
            final String _tmpImageRelativePaths;
            _tmpImageRelativePaths = _cursor.getString(_cursorIndexOfImageRelativePaths);
            final Long _tmpRecommendedReplacementProductId;
            if (_cursor.isNull(_cursorIndexOfRecommendedReplacementProductId)) {
              _tmpRecommendedReplacementProductId = null;
            } else {
              _tmpRecommendedReplacementProductId = _cursor.getLong(_cursorIndexOfRecommendedReplacementProductId);
            }
            final Long _tmpRecommendedReplacementVariantId;
            if (_cursor.isNull(_cursorIndexOfRecommendedReplacementVariantId)) {
              _tmpRecommendedReplacementVariantId = null;
            } else {
              _tmpRecommendedReplacementVariantId = _cursor.getLong(_cursorIndexOfRecommendedReplacementVariantId);
            }
            final String _tmpResolutionNotes;
            _tmpResolutionNotes = _cursor.getString(_cursorIndexOfResolutionNotes);
            final Long _tmpQuotationId;
            if (_cursor.isNull(_cursorIndexOfQuotationId)) {
              _tmpQuotationId = null;
            } else {
              _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new DamageRecordEntity(_tmpId,_tmpProductId,_tmpClientOrSiteName,_tmpOperatingEnvironment,_tmpIssueDescription,_tmpRootCauseAnalysis,_tmpImageRelativePaths,_tmpRecommendedReplacementProductId,_tmpRecommendedReplacementVariantId,_tmpResolutionNotes,_tmpQuotationId,_tmpCreatedAt);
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
  public Object getDamageRecordById(final long id,
      final Continuation<? super DamageRecordEntity> $completion) {
    final String _sql = "SELECT * FROM damage_records WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<DamageRecordEntity>() {
      @Override
      @Nullable
      public DamageRecordEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfClientOrSiteName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientOrSiteName");
          final int _cursorIndexOfOperatingEnvironment = CursorUtil.getColumnIndexOrThrow(_cursor, "operatingEnvironment");
          final int _cursorIndexOfIssueDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "issueDescription");
          final int _cursorIndexOfRootCauseAnalysis = CursorUtil.getColumnIndexOrThrow(_cursor, "rootCauseAnalysis");
          final int _cursorIndexOfImageRelativePaths = CursorUtil.getColumnIndexOrThrow(_cursor, "imageRelativePaths");
          final int _cursorIndexOfRecommendedReplacementProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendedReplacementProductId");
          final int _cursorIndexOfRecommendedReplacementVariantId = CursorUtil.getColumnIndexOrThrow(_cursor, "recommendedReplacementVariantId");
          final int _cursorIndexOfResolutionNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "resolutionNotes");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final DamageRecordEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final Long _tmpProductId;
            if (_cursor.isNull(_cursorIndexOfProductId)) {
              _tmpProductId = null;
            } else {
              _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            }
            final String _tmpClientOrSiteName;
            _tmpClientOrSiteName = _cursor.getString(_cursorIndexOfClientOrSiteName);
            final String _tmpOperatingEnvironment;
            _tmpOperatingEnvironment = _cursor.getString(_cursorIndexOfOperatingEnvironment);
            final String _tmpIssueDescription;
            _tmpIssueDescription = _cursor.getString(_cursorIndexOfIssueDescription);
            final String _tmpRootCauseAnalysis;
            _tmpRootCauseAnalysis = _cursor.getString(_cursorIndexOfRootCauseAnalysis);
            final String _tmpImageRelativePaths;
            _tmpImageRelativePaths = _cursor.getString(_cursorIndexOfImageRelativePaths);
            final Long _tmpRecommendedReplacementProductId;
            if (_cursor.isNull(_cursorIndexOfRecommendedReplacementProductId)) {
              _tmpRecommendedReplacementProductId = null;
            } else {
              _tmpRecommendedReplacementProductId = _cursor.getLong(_cursorIndexOfRecommendedReplacementProductId);
            }
            final Long _tmpRecommendedReplacementVariantId;
            if (_cursor.isNull(_cursorIndexOfRecommendedReplacementVariantId)) {
              _tmpRecommendedReplacementVariantId = null;
            } else {
              _tmpRecommendedReplacementVariantId = _cursor.getLong(_cursorIndexOfRecommendedReplacementVariantId);
            }
            final String _tmpResolutionNotes;
            _tmpResolutionNotes = _cursor.getString(_cursorIndexOfResolutionNotes);
            final Long _tmpQuotationId;
            if (_cursor.isNull(_cursorIndexOfQuotationId)) {
              _tmpQuotationId = null;
            } else {
              _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new DamageRecordEntity(_tmpId,_tmpProductId,_tmpClientOrSiteName,_tmpOperatingEnvironment,_tmpIssueDescription,_tmpRootCauseAnalysis,_tmpImageRelativePaths,_tmpRecommendedReplacementProductId,_tmpRecommendedReplacementVariantId,_tmpResolutionNotes,_tmpQuotationId,_tmpCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
