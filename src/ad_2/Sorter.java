package ad_2;

import ad_2_1.Insertion;
import ad_2_1.Selection;
import ad_2_1.Shell;
import ad_2_2.Merge;
import ad_2_2.Merge3;
import ad_2_2.Merge3Opt;
import ad_2_2.MergeBottomUp;
import ad_2_3.*;
import ad_2_4.HeapSort;

public enum Sorter {
    SELECTION {
        @Override
        public Class<?> getSorterClass() {
            return Selection.class;
        }
    }, INSERTION {
        @Override
        public Class<?> getSorterClass() { return Insertion.class;}
    }, SHELL {
        @Override
        public Class<?> getSorterClass() {return Shell.class;}
    }, MERGE {
        @Override
        public Class<?> getSorterClass() { return Merge.class; }
    }, MERGEBU {
        @Override
        public Class<?> getSorterClass() {
            return MergeBottomUp.class;
        }
    }, MERGE3 {
        @Override
        public Class<?> getSorterClass() {
            return Merge3.class;
        }
    }, MERGE3OPT {
        @Override
        public Class<?> getSorterClass() {
            return Merge3Opt.class;
        }
    }, QUICK {
        @Override
        public Class<?> getSorterClass() {
            return Quick.class;
        }
    }, QUICKINSERTION {
        @Override
        public Class<?> getSorterClass() {
            return QuickPlusInsertion.class;
        }
    }, QUICKMEDIAN3 {
        @Override
        public Class<?> getSorterClass() {
            return QuickMedian3.class;
        }
    }, QUICKMEDIAN5 {
        @Override
        public Class<?> getSorterClass() {
            return QuickMedian5.class;
        }
    }, QUICKMEDIAN11 {
        @Override
        public Class<?> getSorterClass() {
            return QuickMedian11.class;
        }
    }, QUICK3WAY {
        @Override
        public Class<?> getSorterClass() {
            return Quick3Way.class;
        }
    },
    QUICK3WAYINSERTION {
        @Override
        public Class<?> getSorterClass() {
            return Quick3WayPlusInsertion.class;
        }
    }, HEAP {
        @Override
        public Class<?> getSorterClass() {
            return HeapSort.class;
        }
    };

    public abstract Class<?> getSorterClass();
}
