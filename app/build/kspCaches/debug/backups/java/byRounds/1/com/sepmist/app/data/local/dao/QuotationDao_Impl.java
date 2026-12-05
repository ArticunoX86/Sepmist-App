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
import com.sepmist.app.data.local.entity.QuotationEntity;
import com.sepmist.app.data.local.entity.QuotationItemEntity;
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
public final class QuotationDao_Impl implements QuotationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<QuotationEntity> __insertionAdapterOfQuotationEntity;

  private final EntityInsertionAdapter<QuotationItemEntity> __insertionAdapterOfQuotationItemEntity;

  private final EntityDeletionOrUpdateAdapter<QuotationEntity> __deletionAdapterOfQuotationEntity;

  private final EntityDeletionOrUpdateAdapter<QuotationItemEntity> __deletionAdapterOfQuotationItemEntity;

  private final EntityDeletionOrUpdateAdapter<QuotationEntity> __updateAdapterOfQuotationEntity;

  private final EntityDeletionOrUpdateAdapter<QuotationItemEntity> __updateAdapterOfQuotationItemEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearItemsForQuotation;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllQuotationItems;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllQuotations;

  public QuotationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfQuotationEntity = new EntityInsertionAdapter<QuotationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `quotations` (`id`,`quotationNumber`,`clientName`,`clientCompany`,`clientEmail`,`clientPhone`,`siteAddress`,`siteVisitId`,`status`,`subtotal`,`discountTotal`,`taxableValue`,`taxRate`,`taxTotal`,`grandTotal`,`currency`,`notes`,`termsAndConditions`,`revision`,`createdAt`,`updatedAt`,`finalizedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuotationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getQuotationNumber());
        statement.bindString(3, entity.getClientName());
        statement.bindString(4, entity.getClientCompany());
        statement.bindString(5, entity.getClientEmail());
        statement.bindString(6, entity.getClientPhone());
        statement.bindString(7, entity.getSiteAddress());
        if (entity.getSiteVisitId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getSiteVisitId());
        }
        statement.bindString(9, entity.getStatus());
        statement.bindDouble(10, entity.getSubtotal());
        statement.bindDouble(11, entity.getDiscountTotal());
        statement.bindDouble(12, entity.getTaxableValue());
        statement.bindDouble(13, entity.getTaxRate());
        statement.bindDouble(14, entity.getTaxTotal());
        statement.bindDouble(15, entity.getGrandTotal());
        statement.bindString(16, entity.getCurrency());
        statement.bindString(17, entity.getNotes());
        statement.bindString(18, entity.getTermsAndConditions());
        statement.bindLong(19, entity.getRevision());
        statement.bindLong(20, entity.getCreatedAt());
        statement.bindLong(21, entity.getUpdatedAt());
        if (entity.getFinalizedAt() == null) {
          statement.bindNull(22);
        } else {
          statement.bindLong(22, entity.getFinalizedAt());
        }
      }
    };
    this.__insertionAdapterOfQuotationItemEntity = new EntityInsertionAdapter<QuotationItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `quotation_items` (`id`,`quotationId`,`productId`,`variantId`,`productCodeSnapshot`,`productNameSnapshot`,`variantDescriptionSnapshot`,`materialSnapshot`,`specificationSnapshot`,`unitSnapshot`,`unitPriceSnapshot`,`quantity`,`discountAmount`,`taxRateSnapshot`,`taxAmount`,`lineTotal`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuotationItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getQuotationId());
        statement.bindLong(3, entity.getProductId());
        if (entity.getVariantId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getVariantId());
        }
        statement.bindString(5, entity.getProductCodeSnapshot());
        statement.bindString(6, entity.getProductNameSnapshot());
        statement.bindString(7, entity.getVariantDescriptionSnapshot());
        statement.bindString(8, entity.getMaterialSnapshot());
        statement.bindString(9, entity.getSpecificationSnapshot());
        statement.bindString(10, entity.getUnitSnapshot());
        statement.bindDouble(11, entity.getUnitPriceSnapshot());
        statement.bindDouble(12, entity.getQuantity());
        statement.bindDouble(13, entity.getDiscountAmount());
        statement.bindDouble(14, entity.getTaxRateSnapshot());
        statement.bindDouble(15, entity.getTaxAmount());
        statement.bindDouble(16, entity.getLineTotal());
      }
    };
    this.__deletionAdapterOfQuotationEntity = new EntityDeletionOrUpdateAdapter<QuotationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `quotations` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuotationEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__deletionAdapterOfQuotationItemEntity = new EntityDeletionOrUpdateAdapter<QuotationItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `quotation_items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuotationItemEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfQuotationEntity = new EntityDeletionOrUpdateAdapter<QuotationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `quotations` SET `id` = ?,`quotationNumber` = ?,`clientName` = ?,`clientCompany` = ?,`clientEmail` = ?,`clientPhone` = ?,`siteAddress` = ?,`siteVisitId` = ?,`status` = ?,`subtotal` = ?,`discountTotal` = ?,`taxableValue` = ?,`taxRate` = ?,`taxTotal` = ?,`grandTotal` = ?,`currency` = ?,`notes` = ?,`termsAndConditions` = ?,`revision` = ?,`createdAt` = ?,`updatedAt` = ?,`finalizedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuotationEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getQuotationNumber());
        statement.bindString(3, entity.getClientName());
        statement.bindString(4, entity.getClientCompany());
        statement.bindString(5, entity.getClientEmail());
        statement.bindString(6, entity.getClientPhone());
        statement.bindString(7, entity.getSiteAddress());
        if (entity.getSiteVisitId() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getSiteVisitId());
        }
        statement.bindString(9, entity.getStatus());
        statement.bindDouble(10, entity.getSubtotal());
        statement.bindDouble(11, entity.getDiscountTotal());
        statement.bindDouble(12, entity.getTaxableValue());
        statement.bindDouble(13, entity.getTaxRate());
        statement.bindDouble(14, entity.getTaxTotal());
        statement.bindDouble(15, entity.getGrandTotal());
        statement.bindString(16, entity.getCurrency());
        statement.bindString(17, entity.getNotes());
        statement.bindString(18, entity.getTermsAndConditions());
        statement.bindLong(19, entity.getRevision());
        statement.bindLong(20, entity.getCreatedAt());
        statement.bindLong(21, entity.getUpdatedAt());
        if (entity.getFinalizedAt() == null) {
          statement.bindNull(22);
        } else {
          statement.bindLong(22, entity.getFinalizedAt());
        }
        statement.bindLong(23, entity.getId());
      }
    };
    this.__updateAdapterOfQuotationItemEntity = new EntityDeletionOrUpdateAdapter<QuotationItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `quotation_items` SET `id` = ?,`quotationId` = ?,`productId` = ?,`variantId` = ?,`productCodeSnapshot` = ?,`productNameSnapshot` = ?,`variantDescriptionSnapshot` = ?,`materialSnapshot` = ?,`specificationSnapshot` = ?,`unitSnapshot` = ?,`unitPriceSnapshot` = ?,`quantity` = ?,`discountAmount` = ?,`taxRateSnapshot` = ?,`taxAmount` = ?,`lineTotal` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuotationItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getQuotationId());
        statement.bindLong(3, entity.getProductId());
        if (entity.getVariantId() == null) {
          statement.bindNull(4);
        } else {
          statement.bindLong(4, entity.getVariantId());
        }
        statement.bindString(5, entity.getProductCodeSnapshot());
        statement.bindString(6, entity.getProductNameSnapshot());
        statement.bindString(7, entity.getVariantDescriptionSnapshot());
        statement.bindString(8, entity.getMaterialSnapshot());
        statement.bindString(9, entity.getSpecificationSnapshot());
        statement.bindString(10, entity.getUnitSnapshot());
        statement.bindDouble(11, entity.getUnitPriceSnapshot());
        statement.bindDouble(12, entity.getQuantity());
        statement.bindDouble(13, entity.getDiscountAmount());
        statement.bindDouble(14, entity.getTaxRateSnapshot());
        statement.bindDouble(15, entity.getTaxAmount());
        statement.bindDouble(16, entity.getLineTotal());
        statement.bindLong(17, entity.getId());
      }
    };
    this.__preparedStmtOfClearItemsForQuotation = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM quotation_items WHERE quotationId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllQuotationItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM quotation_items";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAllQuotations = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM quotations";
        return _query;
      }
    };
  }

  @Override
  public Object insertQuotation(final QuotationEntity quotation,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfQuotationEntity.insertAndReturnId(quotation);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertQuotations(final List<QuotationEntity> quotations,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuotationEntity.insert(quotations);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertQuotationItem(final QuotationItemEntity item,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfQuotationItemEntity.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertQuotationItems(final List<QuotationItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuotationItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteQuotation(final QuotationEntity quotation,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfQuotationEntity.handle(quotation);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteQuotationItem(final QuotationItemEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfQuotationItemEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateQuotation(final QuotationEntity quotation,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfQuotationEntity.handle(quotation);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateQuotationItem(final QuotationItemEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfQuotationItemEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearItemsForQuotation(final long quotationId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearItemsForQuotation.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, quotationId);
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
          __preparedStmtOfClearItemsForQuotation.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllQuotationItems(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllQuotationItems.acquire();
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
          __preparedStmtOfDeleteAllQuotationItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllQuotations(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllQuotations.acquire();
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
          __preparedStmtOfDeleteAllQuotations.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<QuotationEntity>> getAllQuotations() {
    final String _sql = "SELECT * FROM quotations ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotations"}, new Callable<List<QuotationEntity>>() {
      @Override
      @NonNull
      public List<QuotationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final List<QuotationEntity> _result = new ArrayList<QuotationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuotationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _item = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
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
  public Object getAllQuotationsSync(
      final Continuation<? super List<QuotationEntity>> $completion) {
    final String _sql = "SELECT * FROM quotations ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuotationEntity>>() {
      @Override
      @NonNull
      public List<QuotationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final List<QuotationEntity> _result = new ArrayList<QuotationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuotationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _item = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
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
  public Flow<List<QuotationEntity>> getRecentQuotations(final int limit) {
    final String _sql = "SELECT * FROM quotations ORDER BY updatedAt DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotations"}, new Callable<List<QuotationEntity>>() {
      @Override
      @NonNull
      public List<QuotationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final List<QuotationEntity> _result = new ArrayList<QuotationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuotationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _item = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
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
  public Flow<List<QuotationEntity>> getQuotationsByStatus(final String status) {
    final String _sql = "SELECT * FROM quotations WHERE status = ? ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, status);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotations"}, new Callable<List<QuotationEntity>>() {
      @Override
      @NonNull
      public List<QuotationEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final List<QuotationEntity> _result = new ArrayList<QuotationEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuotationEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _item = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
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
  public Object getQuotationById(final long id,
      final Continuation<? super QuotationEntity> $completion) {
    final String _sql = "SELECT * FROM quotations WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<QuotationEntity>() {
      @Override
      @Nullable
      public QuotationEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final QuotationEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _result = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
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
  public Flow<QuotationEntity> getQuotationByIdFlow(final long id) {
    final String _sql = "SELECT * FROM quotations WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotations"}, new Callable<QuotationEntity>() {
      @Override
      @Nullable
      public QuotationEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final QuotationEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _result = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
          } else {
            _result = null;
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
  public Object getDraftQuotation(final Continuation<? super QuotationEntity> $completion) {
    final String _sql = "SELECT * FROM quotations WHERE status = 'DRAFT' ORDER BY updatedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<QuotationEntity>() {
      @Override
      @Nullable
      public QuotationEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final QuotationEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _result = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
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
  public Flow<QuotationEntity> getDraftQuotationFlow() {
    final String _sql = "SELECT * FROM quotations WHERE status = 'DRAFT' ORDER BY updatedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotations"}, new Callable<QuotationEntity>() {
      @Override
      @Nullable
      public QuotationEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationNumber");
          final int _cursorIndexOfClientName = CursorUtil.getColumnIndexOrThrow(_cursor, "clientName");
          final int _cursorIndexOfClientCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "clientCompany");
          final int _cursorIndexOfClientEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "clientEmail");
          final int _cursorIndexOfClientPhone = CursorUtil.getColumnIndexOrThrow(_cursor, "clientPhone");
          final int _cursorIndexOfSiteAddress = CursorUtil.getColumnIndexOrThrow(_cursor, "siteAddress");
          final int _cursorIndexOfSiteVisitId = CursorUtil.getColumnIndexOrThrow(_cursor, "siteVisitId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSubtotal = CursorUtil.getColumnIndexOrThrow(_cursor, "subtotal");
          final int _cursorIndexOfDiscountTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "discountTotal");
          final int _cursorIndexOfTaxableValue = CursorUtil.getColumnIndexOrThrow(_cursor, "taxableValue");
          final int _cursorIndexOfTaxRate = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRate");
          final int _cursorIndexOfTaxTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "taxTotal");
          final int _cursorIndexOfGrandTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "grandTotal");
          final int _cursorIndexOfCurrency = CursorUtil.getColumnIndexOrThrow(_cursor, "currency");
          final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
          final int _cursorIndexOfTermsAndConditions = CursorUtil.getColumnIndexOrThrow(_cursor, "termsAndConditions");
          final int _cursorIndexOfRevision = CursorUtil.getColumnIndexOrThrow(_cursor, "revision");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfFinalizedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "finalizedAt");
          final QuotationEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpQuotationNumber;
            _tmpQuotationNumber = _cursor.getString(_cursorIndexOfQuotationNumber);
            final String _tmpClientName;
            _tmpClientName = _cursor.getString(_cursorIndexOfClientName);
            final String _tmpClientCompany;
            _tmpClientCompany = _cursor.getString(_cursorIndexOfClientCompany);
            final String _tmpClientEmail;
            _tmpClientEmail = _cursor.getString(_cursorIndexOfClientEmail);
            final String _tmpClientPhone;
            _tmpClientPhone = _cursor.getString(_cursorIndexOfClientPhone);
            final String _tmpSiteAddress;
            _tmpSiteAddress = _cursor.getString(_cursorIndexOfSiteAddress);
            final Long _tmpSiteVisitId;
            if (_cursor.isNull(_cursorIndexOfSiteVisitId)) {
              _tmpSiteVisitId = null;
            } else {
              _tmpSiteVisitId = _cursor.getLong(_cursorIndexOfSiteVisitId);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final double _tmpSubtotal;
            _tmpSubtotal = _cursor.getDouble(_cursorIndexOfSubtotal);
            final double _tmpDiscountTotal;
            _tmpDiscountTotal = _cursor.getDouble(_cursorIndexOfDiscountTotal);
            final double _tmpTaxableValue;
            _tmpTaxableValue = _cursor.getDouble(_cursorIndexOfTaxableValue);
            final double _tmpTaxRate;
            _tmpTaxRate = _cursor.getDouble(_cursorIndexOfTaxRate);
            final double _tmpTaxTotal;
            _tmpTaxTotal = _cursor.getDouble(_cursorIndexOfTaxTotal);
            final double _tmpGrandTotal;
            _tmpGrandTotal = _cursor.getDouble(_cursorIndexOfGrandTotal);
            final String _tmpCurrency;
            _tmpCurrency = _cursor.getString(_cursorIndexOfCurrency);
            final String _tmpNotes;
            _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
            final String _tmpTermsAndConditions;
            _tmpTermsAndConditions = _cursor.getString(_cursorIndexOfTermsAndConditions);
            final int _tmpRevision;
            _tmpRevision = _cursor.getInt(_cursorIndexOfRevision);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            final Long _tmpFinalizedAt;
            if (_cursor.isNull(_cursorIndexOfFinalizedAt)) {
              _tmpFinalizedAt = null;
            } else {
              _tmpFinalizedAt = _cursor.getLong(_cursorIndexOfFinalizedAt);
            }
            _result = new QuotationEntity(_tmpId,_tmpQuotationNumber,_tmpClientName,_tmpClientCompany,_tmpClientEmail,_tmpClientPhone,_tmpSiteAddress,_tmpSiteVisitId,_tmpStatus,_tmpSubtotal,_tmpDiscountTotal,_tmpTaxableValue,_tmpTaxRate,_tmpTaxTotal,_tmpGrandTotal,_tmpCurrency,_tmpNotes,_tmpTermsAndConditions,_tmpRevision,_tmpCreatedAt,_tmpUpdatedAt,_tmpFinalizedAt);
          } else {
            _result = null;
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
  public Object countQuotationsUsingProduct(final long productId,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM quotation_items WHERE productId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, productId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Flow<List<QuotationItemEntity>> getItemsForQuotation(final long quotationId) {
    final String _sql = "SELECT * FROM quotation_items WHERE quotationId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, quotationId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quotation_items"}, new Callable<List<QuotationItemEntity>>() {
      @Override
      @NonNull
      public List<QuotationItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantId = CursorUtil.getColumnIndexOrThrow(_cursor, "variantId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfVariantDescriptionSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "variantDescriptionSnapshot");
          final int _cursorIndexOfMaterialSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "materialSnapshot");
          final int _cursorIndexOfSpecificationSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "specificationSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "discountAmount");
          final int _cursorIndexOfTaxRateSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRateSnapshot");
          final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
          final int _cursorIndexOfLineTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "lineTotal");
          final List<QuotationItemEntity> _result = new ArrayList<QuotationItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuotationItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpQuotationId;
            _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final Long _tmpVariantId;
            if (_cursor.isNull(_cursorIndexOfVariantId)) {
              _tmpVariantId = null;
            } else {
              _tmpVariantId = _cursor.getLong(_cursorIndexOfVariantId);
            }
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final String _tmpVariantDescriptionSnapshot;
            _tmpVariantDescriptionSnapshot = _cursor.getString(_cursorIndexOfVariantDescriptionSnapshot);
            final String _tmpMaterialSnapshot;
            _tmpMaterialSnapshot = _cursor.getString(_cursorIndexOfMaterialSnapshot);
            final String _tmpSpecificationSnapshot;
            _tmpSpecificationSnapshot = _cursor.getString(_cursorIndexOfSpecificationSnapshot);
            final String _tmpUnitSnapshot;
            _tmpUnitSnapshot = _cursor.getString(_cursorIndexOfUnitSnapshot);
            final double _tmpUnitPriceSnapshot;
            _tmpUnitPriceSnapshot = _cursor.getDouble(_cursorIndexOfUnitPriceSnapshot);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final double _tmpDiscountAmount;
            _tmpDiscountAmount = _cursor.getDouble(_cursorIndexOfDiscountAmount);
            final double _tmpTaxRateSnapshot;
            _tmpTaxRateSnapshot = _cursor.getDouble(_cursorIndexOfTaxRateSnapshot);
            final double _tmpTaxAmount;
            _tmpTaxAmount = _cursor.getDouble(_cursorIndexOfTaxAmount);
            final double _tmpLineTotal;
            _tmpLineTotal = _cursor.getDouble(_cursorIndexOfLineTotal);
            _item = new QuotationItemEntity(_tmpId,_tmpQuotationId,_tmpProductId,_tmpVariantId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpVariantDescriptionSnapshot,_tmpMaterialSnapshot,_tmpSpecificationSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpQuantity,_tmpDiscountAmount,_tmpTaxRateSnapshot,_tmpTaxAmount,_tmpLineTotal);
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
  public Object getItemsForQuotationSync(final long quotationId,
      final Continuation<? super List<QuotationItemEntity>> $completion) {
    final String _sql = "SELECT * FROM quotation_items WHERE quotationId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, quotationId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuotationItemEntity>>() {
      @Override
      @NonNull
      public List<QuotationItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantId = CursorUtil.getColumnIndexOrThrow(_cursor, "variantId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfVariantDescriptionSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "variantDescriptionSnapshot");
          final int _cursorIndexOfMaterialSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "materialSnapshot");
          final int _cursorIndexOfSpecificationSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "specificationSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "discountAmount");
          final int _cursorIndexOfTaxRateSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRateSnapshot");
          final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
          final int _cursorIndexOfLineTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "lineTotal");
          final List<QuotationItemEntity> _result = new ArrayList<QuotationItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuotationItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpQuotationId;
            _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final Long _tmpVariantId;
            if (_cursor.isNull(_cursorIndexOfVariantId)) {
              _tmpVariantId = null;
            } else {
              _tmpVariantId = _cursor.getLong(_cursorIndexOfVariantId);
            }
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final String _tmpVariantDescriptionSnapshot;
            _tmpVariantDescriptionSnapshot = _cursor.getString(_cursorIndexOfVariantDescriptionSnapshot);
            final String _tmpMaterialSnapshot;
            _tmpMaterialSnapshot = _cursor.getString(_cursorIndexOfMaterialSnapshot);
            final String _tmpSpecificationSnapshot;
            _tmpSpecificationSnapshot = _cursor.getString(_cursorIndexOfSpecificationSnapshot);
            final String _tmpUnitSnapshot;
            _tmpUnitSnapshot = _cursor.getString(_cursorIndexOfUnitSnapshot);
            final double _tmpUnitPriceSnapshot;
            _tmpUnitPriceSnapshot = _cursor.getDouble(_cursorIndexOfUnitPriceSnapshot);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final double _tmpDiscountAmount;
            _tmpDiscountAmount = _cursor.getDouble(_cursorIndexOfDiscountAmount);
            final double _tmpTaxRateSnapshot;
            _tmpTaxRateSnapshot = _cursor.getDouble(_cursorIndexOfTaxRateSnapshot);
            final double _tmpTaxAmount;
            _tmpTaxAmount = _cursor.getDouble(_cursorIndexOfTaxAmount);
            final double _tmpLineTotal;
            _tmpLineTotal = _cursor.getDouble(_cursorIndexOfLineTotal);
            _item = new QuotationItemEntity(_tmpId,_tmpQuotationId,_tmpProductId,_tmpVariantId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpVariantDescriptionSnapshot,_tmpMaterialSnapshot,_tmpSpecificationSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpQuantity,_tmpDiscountAmount,_tmpTaxRateSnapshot,_tmpTaxAmount,_tmpLineTotal);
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
  public Object getAllQuotationItemsSync(
      final Continuation<? super List<QuotationItemEntity>> $completion) {
    final String _sql = "SELECT * FROM quotation_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuotationItemEntity>>() {
      @Override
      @NonNull
      public List<QuotationItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuotationId = CursorUtil.getColumnIndexOrThrow(_cursor, "quotationId");
          final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "productId");
          final int _cursorIndexOfVariantId = CursorUtil.getColumnIndexOrThrow(_cursor, "variantId");
          final int _cursorIndexOfProductCodeSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productCodeSnapshot");
          final int _cursorIndexOfProductNameSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "productNameSnapshot");
          final int _cursorIndexOfVariantDescriptionSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "variantDescriptionSnapshot");
          final int _cursorIndexOfMaterialSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "materialSnapshot");
          final int _cursorIndexOfSpecificationSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "specificationSnapshot");
          final int _cursorIndexOfUnitSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitSnapshot");
          final int _cursorIndexOfUnitPriceSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "unitPriceSnapshot");
          final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
          final int _cursorIndexOfDiscountAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "discountAmount");
          final int _cursorIndexOfTaxRateSnapshot = CursorUtil.getColumnIndexOrThrow(_cursor, "taxRateSnapshot");
          final int _cursorIndexOfTaxAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "taxAmount");
          final int _cursorIndexOfLineTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "lineTotal");
          final List<QuotationItemEntity> _result = new ArrayList<QuotationItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuotationItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpQuotationId;
            _tmpQuotationId = _cursor.getLong(_cursorIndexOfQuotationId);
            final long _tmpProductId;
            _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
            final Long _tmpVariantId;
            if (_cursor.isNull(_cursorIndexOfVariantId)) {
              _tmpVariantId = null;
            } else {
              _tmpVariantId = _cursor.getLong(_cursorIndexOfVariantId);
            }
            final String _tmpProductCodeSnapshot;
            _tmpProductCodeSnapshot = _cursor.getString(_cursorIndexOfProductCodeSnapshot);
            final String _tmpProductNameSnapshot;
            _tmpProductNameSnapshot = _cursor.getString(_cursorIndexOfProductNameSnapshot);
            final String _tmpVariantDescriptionSnapshot;
            _tmpVariantDescriptionSnapshot = _cursor.getString(_cursorIndexOfVariantDescriptionSnapshot);
            final String _tmpMaterialSnapshot;
            _tmpMaterialSnapshot = _cursor.getString(_cursorIndexOfMaterialSnapshot);
            final String _tmpSpecificationSnapshot;
            _tmpSpecificationSnapshot = _cursor.getString(_cursorIndexOfSpecificationSnapshot);
            final String _tmpUnitSnapshot;
            _tmpUnitSnapshot = _cursor.getString(_cursorIndexOfUnitSnapshot);
            final double _tmpUnitPriceSnapshot;
            _tmpUnitPriceSnapshot = _cursor.getDouble(_cursorIndexOfUnitPriceSnapshot);
            final double _tmpQuantity;
            _tmpQuantity = _cursor.getDouble(_cursorIndexOfQuantity);
            final double _tmpDiscountAmount;
            _tmpDiscountAmount = _cursor.getDouble(_cursorIndexOfDiscountAmount);
            final double _tmpTaxRateSnapshot;
            _tmpTaxRateSnapshot = _cursor.getDouble(_cursorIndexOfTaxRateSnapshot);
            final double _tmpTaxAmount;
            _tmpTaxAmount = _cursor.getDouble(_cursorIndexOfTaxAmount);
            final double _tmpLineTotal;
            _tmpLineTotal = _cursor.getDouble(_cursorIndexOfLineTotal);
            _item = new QuotationItemEntity(_tmpId,_tmpQuotationId,_tmpProductId,_tmpVariantId,_tmpProductCodeSnapshot,_tmpProductNameSnapshot,_tmpVariantDescriptionSnapshot,_tmpMaterialSnapshot,_tmpSpecificationSnapshot,_tmpUnitSnapshot,_tmpUnitPriceSnapshot,_tmpQuantity,_tmpDiscountAmount,_tmpTaxRateSnapshot,_tmpTaxAmount,_tmpLineTotal);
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
