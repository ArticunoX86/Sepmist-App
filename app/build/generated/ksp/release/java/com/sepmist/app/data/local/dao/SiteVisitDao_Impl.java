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
import com.sepmist.app.data.local.entity.SiteVisitEntity;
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
public final class SiteVisitDao_Impl implements SiteVisitDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SiteVisitEntity> __insertionAdapterOfSiteVisitEntity;

  private final EntityDeletionOrUpdateAdapter<SiteVisitEntity> __deletionAdapterOfSiteVisitEntity;

  private final EntityDeletionOrUpdateAdapter<SiteVisitEntity> __updateAdapterOfSiteVisitEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public SiteVisitDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSiteVisitEntity = new EntityInsertionAdapter<SiteVisitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `site_visits` (`id`,`siteName`,`customerName`,`address`,`contactPerson`,`phone`,`visitDate`,`engineerName`,`technicalObservations`,`operatingConditions`,`requiredProductsSummary`,`notes`,`quotationId`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SiteVisitEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSiteName());
        statement.bindString(3, entity.getCustomerName());
        statement.bindString(4, entity.getAddress());
        statement.bindString(5, entity.getContactPerson());
        statement.bindString(6, entity.getPhone());
        statement.bindLong(7, entity.getVisitDate());
        statement.bindString(8, entity.getEngineerName());
        statement.bindString(9, entity.getTechnicalObservations());
        statement.bindString(10, entity.getOperatingConditions());
        statement.bindString(11, entity.getRequiredProductsSummary());
        statement.bindString(12, entity.getNotes());
        if (entity.getQuotationId() == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, entity.getQuotationId());
        }
        statement.bindLong(14, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfSiteVisitEntity = new EntityDeletionOrUpdateAdapter<SiteVisitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `site_visits` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SiteVisitEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfSiteVisitEntity = new EntityDeletionOrUpdateAdapter<SiteVisitEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `site_visits` SET `id` = ?,`siteName` = ?,`customerName` = ?,`address` = ?,`contactPerson` = ?,`phone` = ?,`visitDate` = ?,`engineerName` = ?,`technicalObservations` = ?,`operatingConditions` = ?,`requiredProductsSummary` = ?,`notes` = ?,`quotationId` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SiteVisitEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSiteName());
        statement.bindString(3, entity.getCustomerName());
        statement.bindString(4, entity.getAddress());
        statement.bindString(5, entity.getContactPerson());
        statement.bindString(6, entity.getPhone());
        statement.bindLong(7, entity.getVisitDate());
        statement.bindString(8, entity.getEngineerName());
        statement.bindString(9, entity.getTechnicalObservations());
        statement.bindString(10, entity.getOperatingConditions());
        statement.bindString(11, entity.getRequiredProductsSummary());
        statement.bindString(12, entity.getNotes());
        if (entity.getQuotationId() == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, entity.getQuotationId());
        }
        statement.bindLong(14, entity.getCreatedAt());
        statement.bindLong(15, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM site_visits";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final SiteVisitEntity siteVisit,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSiteVisitEntity.insertAndReturnId(siteVisit);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<SiteVisitEntity> siteVisits,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSiteVisitEntity.insert(siteVisits);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final SiteVisitEntity siteVisit,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSiteVisitEntity.handle(siteVisit);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final SiteVisitEntity siteVisit,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSiteVisitEntity.handle(siteVisit);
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
  public Flow<List<SiteVisitEntity>> getAllSiteVisits() {
    final String _sql = "SELECT * FROM site_visits ORDER BY visitDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"site_visits"}, new Callable<List<SiteVisitEntity>>() {
      @Override
      @NonNull
      public List<SiteVisitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSiteName = CursorUtil.getColumnIndexOrThrow(_cursor, "siteName");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfContactPerson = CursorUtil.getColumnIndexOrThrow(_cursor, "contactPerson");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfEngineerName = CursorUtil.getColumnIndexOrThrow(_cursor, "engineerName");
          final int _cursorIndexOfTechnicalObservations = CursorUtil.getColumnIndexOrThrow(_cursor, "technicalObservations");
          final int _cursorIndexOfOperatingConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "operatingConditions");
          final int _cursorIndexOfRequiredProductsSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "requiredProductsSummary");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<SiteVisitEntity> _result = new ArrayList<SiteVisitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SiteVisitEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSiteName;
            _tmpSiteName = _cursor.getString(_cursorIndexOfSiteName);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpContactPerson;
            _tmpContactPerson = _cursor.getString(_cursorIndexOfContactPerson);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpEngineerName;
            _tmpEngineerName = _cursor.getString(_cursorIndexOfEngineerName);
            final String _tmpTechnicalObservations;
            _tmpTechnicalObservations = _cursor.getString(_cursorIndexOfTechnicalObservations);
            final String _tmpOperatingConditions;
            _tmpOperatingConditions = _cursor.getString(_cursorIndexOfOperatingConditions);
            final String _tmpRequiredProductsSummary;
            _tmpRequiredProductsSummary = _cursor.getString(_cursorIndexOfRequiredProductsSummary);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Long _tmpQuotationId;
            if (_cursor.isNull(_cursorIndexOfQuotationId)) {
              _tmpQuotationId = null;
            } else {
              _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new SiteVisitEntity(_tmpId,_tmpSiteName,_tmpCustomerName,_tmpAddress,_tmpContactPerson,_tmpPhone,_tmpVisitDate,_tmpEngineerName,_tmpTechnicalObservations,_tmpOperatingConditions,_tmpRequiredProductsSummary,_tmpNotes,_tmpQuotationId,_tmpCreatedAt);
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
  public Object getAllSiteVisitsSync(
      final Continuation<? super List<SiteVisitEntity>> $completion) {
    final String _sql = "SELECT * FROM site_visits ORDER BY visitDate DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SiteVisitEntity>>() {
      @Override
      @NonNull
      public List<SiteVisitEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSiteName = CursorUtil.getColumnIndexOrThrow(_cursor, "siteName");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfContactPerson = CursorUtil.getColumnIndexOrThrow(_cursor, "contactPerson");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfEngineerName = CursorUtil.getColumnIndexOrThrow(_cursor, "engineerName");
          final int _cursorIndexOfTechnicalObservations = CursorUtil.getColumnIndexOrThrow(_cursor, "technicalObservations");
          final int _cursorIndexOfOperatingConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "operatingConditions");
          final int _cursorIndexOfRequiredProductsSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "requiredProductsSummary");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<SiteVisitEntity> _result = new ArrayList<SiteVisitEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SiteVisitEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSiteName;
            _tmpSiteName = _cursor.getString(_cursorIndexOfSiteName);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpContactPerson;
            _tmpContactPerson = _cursor.getString(_cursorIndexOfContactPerson);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpEngineerName;
            _tmpEngineerName = _cursor.getString(_cursorIndexOfEngineerName);
            final String _tmpTechnicalObservations;
            _tmpTechnicalObservations = _cursor.getString(_cursorIndexOfTechnicalObservations);
            final String _tmpOperatingConditions;
            _tmpOperatingConditions = _cursor.getString(_cursorIndexOfOperatingConditions);
            final String _tmpRequiredProductsSummary;
            _tmpRequiredProductsSummary = _cursor.getString(_cursorIndexOfRequiredProductsSummary);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Long _tmpQuotationId;
            if (_cursor.isNull(_cursorIndexOfQuotationId)) {
              _tmpQuotationId = null;
            } else {
              _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new SiteVisitEntity(_tmpId,_tmpSiteName,_tmpCustomerName,_tmpAddress,_tmpContactPerson,_tmpPhone,_tmpVisitDate,_tmpEngineerName,_tmpTechnicalObservations,_tmpOperatingConditions,_tmpRequiredProductsSummary,_tmpNotes,_tmpQuotationId,_tmpCreatedAt);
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
  public Object getSiteVisitById(final long id,
      final Continuation<? super SiteVisitEntity> $completion) {
    final String _sql = "SELECT * FROM site_visits WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<SiteVisitEntity>() {
      @Override
      @Nullable
      public SiteVisitEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSiteName = CursorUtil.getColumnIndexOrThrow(_cursor, "siteName");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "address");
          final int _cursorIndexOfContactPerson = CursorUtil.getColumnIndexOrThrow(_cursor, "contactPerson");
          final int _cursorIndexOfPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "phone");
          final int _cursorIndexOfVisitDate = CursorUtil.getColumnIndexOrThrow(_cursor, "visitDate");
          final int _cursorIndexOfEngineerName = CursorUtil.getColumnIndexOrThrow(_cursor, "engineerName");
          final int _cursorIndexOfTechnicalObservations = CursorUtil.getColumnIndexOrThrow(_cursor, "technicalObservations");
          final int _cursorIndexOfOperatingConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "operatingConditions");
          final int _cursorIndexOfRequiredProductsSummary = CursorUtil.getColumnIndexOrThrow(_cursor, "requiredProductsSummary");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final SiteVisitEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSiteName;
            _tmpSiteName = _cursor.getString(_cursorIndexOfSiteName);
            final String _tmpCustomerName;
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            final String _tmpAddress;
            _tmpAddress = _cursor.getString(_cursorIndexOfAddress);
            final String _tmpContactPerson;
            _tmpContactPerson = _cursor.getString(_cursorIndexOfContactPerson);
            final String _tmpPhone;
            _tmpPhone = _cursor.getString(_cursorIndexOfPhone);
            final long _tmpVisitDate;
            _tmpVisitDate = _cursor.getLong(_cursorIndexOfVisitDate);
            final String _tmpEngineerName;
            _tmpEngineerName = _cursor.getString(_cursorIndexOfEngineerName);
            final String _tmpTechnicalObservations;
            _tmpTechnicalObservations = _cursor.getString(_cursorIndexOfTechnicalObservations);
            final String _tmpOperatingConditions;
            _tmpOperatingConditions = _cursor.getString(_cursorIndexOfOperatingConditions);
            final String _tmpRequiredProductsSummary;
            _tmpRequiredProductsSummary = _cursor.getString(_cursorIndexOfRequiredProductsSummary);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final Long _tmpQuotationId;
            if (_cursor.isNull(_cursorIndexOfQuotationId)) {
              _tmpQuotationId = null;
            } else {
              _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new SiteVisitEntity(_tmpId,_tmpSiteName,_tmpCustomerName,_tmpAddress,_tmpContactPerson,_tmpPhone,_tmpVisitDate,_tmpEngineerName,_tmpTechnicalObservations,_tmpOperatingConditions,_tmpRequiredProductsSummary,_tmpNotes,_tmpQuotationId,_tmpCreatedAt);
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
